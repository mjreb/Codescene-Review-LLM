# Multi-stage Dockerfile for Agent Application
FROM openjdk:17-jdk-slim as builder

# Application metadata
LABEL maintainer="development-team@agentapp.com"
LABEL version="1.0.0"
LABEL description="Agent Application MVP - ReAct Pattern Implementation"

# Install Maven
RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy Maven files
COPY pom.xml .
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Production stage
FROM openjdk:17-jre-slim

# Install curl for health checks
RUN apt-get update && \
    apt-get install -y curl && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Create application user
RUN groupadd -r agentapp && useradd -r -g agentapp agentapp

# Set working directory
WORKDIR /app

# Copy application JAR from builder stage
COPY --from=builder /app/target/agent-application-1.0.0-SNAPSHOT.jar app.jar

# Create logs directory
RUN mkdir -p /var/log/agent-application && \
    chown -R agentapp:agentapp /var/log/agent-application

# Change ownership of app directory
RUN chown -R agentapp:agentapp /app

# Switch to non-root user
USER agentapp

# Expose ports
EXPOSE 8080 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

# JVM options for containerized environment
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
