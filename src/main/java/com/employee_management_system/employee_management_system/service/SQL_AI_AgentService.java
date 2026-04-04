package com.employee_management_system.employee_management_system.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SQL_AI_AgentService {

    private final OllamaChatModel ollamaChatModel;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // nice human-readable date
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMMM d, yyyy");

    public SQL_AI_AgentService(OllamaChatModel ollamaChatModel, JdbcTemplate jdbcTemplate) {
        this.ollamaChatModel = ollamaChatModel;
        this.jdbcTemplate = jdbcTemplate;
    }

    public String processQuestion(String question) {
        String prompt = """
                You are an expert SQL assistant.

                Database schema:
                TABLE employees(
                                    employee_id INT,
                                    full_name VARCHAR,
                                    email VARCHAR,
                                    phone_number VARCHAR,
                                    gender VARCHAR,
                                    salary DECIMAL,
                                    date_hired DATE,
                                    job_id INT  -- FK → jobs.id
                                )

                                TABLE jobs(
                                    id INT,
                                    job_title VARCHAR
                                )
                User question: "%s"

                Return ONLY a JSON object in this exact format:
                {
                  "report_title": "<short descriptive title>",
                  "sql_query": "<a valid SQL SELECT query only>",
                  "notes": "<short explanation of what this query returns>"
                }

                Rules:
                - Only generate SELECT queries.
                - Use JOIN employees.job_id = jobs.id when job titles are needed.
                - Never invent columns that don’t exist.
                - Return only JSON — no markdown or extra text.
                - Never use INSERT, UPDATE, DELETE, DROP or other unsafe commands.
                """.formatted(question);

        ChatResponse llmResp = ollamaChatModel.call(new Prompt(prompt));
        String rawResponse = llmResp.getResult().getOutput().getText().trim();

        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String sql = root.path("sql_query").asText("");
            String title = root.path("report_title").asText("");
            String notes = root.path("notes").asText("");

            if (sql.isBlank() || !sql.trim().toLowerCase().startsWith("select")) {
                throw new IllegalArgumentException("Only valid SELECT queries are allowed.");
            }

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            String answer = buildAnswer(rows);

            return objectMapper.writeValueAsString(Map.of(
                    "answer", answer,
                    "sql_query", sql,
                    "results", rows
            ));
        } catch (Exception e) {
            throw new RuntimeException("Error processing model response: " + rawResponse, e);
        }
    }

    // 👉 produce a clean human-friendly answer (no notes / no “query returned …”)
    private String buildAnswer(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return "No matching records were found.";
        }

        // preferred columns for list-style answers
        List<String> preferred = List.of("full_name", "job_title", "date_hired", "email", "phone_number");

        Map<String, Object> first = rows.get(0);
        String key = preferred.stream().filter(first::containsKey).findFirst()
                .orElse(first.keySet().iterator().next());

        // collect values
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (Map<String, Object> r : rows) {
            Object v = r.get(key);
            if (v != null) values.add(formatValue(v));
        }

        // choose a label
        String label;
        if ("full_name".equals(key)) label = "Employees";
        else if ("job_title".equals(key)) label = "Job titles";
        else label = prettifyKey(key);

        // for single row with extra details (like hire date)
        if (rows.size() == 1 && rows.get(0).containsKey("date_hired") && rows.get(0).containsKey("full_name")) {
            String name = String.valueOf(rows.get(0).get("full_name"));
            String date = formatValue(rows.get(0).get("date_hired"));
            return String.format("%s was hired on %s.", name, date);
        }

        return String.format("%s: %s.", label, String.join(", ", values));
    }

    private String prettifyKey(String key) {
        return Arrays.stream(key.split("_"))
                .map(s -> Character.toUpperCase(s.charAt(0)) + s.substring(1))
                .collect(Collectors.joining(" "));
    }

    private String formatValue(Object v) {
        if (v == null) return "";
        if (v instanceof java.sql.Date)
            return ((java.sql.Date) v).toLocalDate().format(DATE_FMT);
        if (v instanceof Timestamp)
            return ((Timestamp) v).toLocalDateTime().toLocalDate().format(DATE_FMT);
        return String.valueOf(v);
    }
}
