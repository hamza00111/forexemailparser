# Multi-stage build for optimized image
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy POM and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -g 1000 app && \
    adduser -u 1000 -G app -D app

WORKDIR /app

# Copy the built JAR from builder stage
COPY --from=builder /app/target/forex-email-parser-0.0.1-SNAPSHOT.jar app.jar

# Create emailparser command script
RUN echo '#!/bin/sh' > /usr/local/bin/emailparser && \
    echo 'java -jar /app/app.jar "$@"' >> /usr/local/bin/emailparser && \
    chmod +x /usr/local/bin/emailparser

# Create entrypoint script
RUN echo '#!/bin/sh' > /usr/local/bin/docker-entrypoint.sh && \
    echo 'if [ "$#" -eq 0 ] || [ "$1" = "web" ]; then' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  # Start web server without CLI' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  java -Dspring.profiles.active=web -jar /app/app.jar' >> /usr/local/bin/docker-entrypoint.sh && \
    echo 'elif [ "$1" = "daemon" ]; then' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  # Keep container alive for docker exec' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  tail -f /dev/null' >> /usr/local/bin/docker-entrypoint.sh && \
    echo 'else' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  # CLI mode' >> /usr/local/bin/docker-entrypoint.sh && \
    echo '  java -jar /app/app.jar "$@"' >> /usr/local/bin/docker-entrypoint.sh && \
    echo 'fi' >> /usr/local/bin/docker-entrypoint.sh && \
    chmod +x /usr/local/bin/docker-entrypoint.sh

# Change ownership to app user
RUN chown app:app app.jar

# Switch to non-root user
USER app

# Create a volume for email files
VOLUME ["/emails"]

# Expose port (if needed for web interface)
EXPOSE 8080

# Use the smart entrypoint
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
