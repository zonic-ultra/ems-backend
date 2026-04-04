package com.employee_management_system.employee_management_system.controller;

import com.employee_management_system.employee_management_system.service.SQL_AI_AgentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000") // allow React dev server
@RestController
@RequestMapping("/api/chat")
public class SQL_AI_AgentController {

    private final SQL_AI_AgentService sqlAiAgentService;

    public SQL_AI_AgentController(SQL_AI_AgentService sqlAiAgentService) {
        this.sqlAiAgentService = sqlAiAgentService;
    }

    @GetMapping(value = "/ask", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<String> askQuestion(@RequestParam String question) {
        System.out.println("Question: " + question);
        String jsonRes = sqlAiAgentService.processQuestion(question);
        return ResponseEntity.ok(jsonRes);
    }
}
