# Use a lightweight base image with Java 21
FROM eclipse-temurin:21-jdk-alpine

# Copy the built JAR file from target directory
COPY ./target/employee-management-system-0.0.1-SNAPSHOT.jar app.jar

# Run the application
ENTRYPOINT ["java", "-jar", "/app.jar"]