# Catalog API Dockerfile - Multi-stage build with Paketo Buildpacks
# This Dockerfile is used by Spring Boot Maven Plugin for buildpack-based image creation

# Stage 1: Build with Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY catalog-api/pom.xml .

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy source code
COPY catalog-api/src ./src

# Build application
RUN mvn clean package -DskipTests

# Stage 2: Runtime (using JRE)
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Create non-root user
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup

# Copy built jar
COPY --from=build /app/target/catalog-api-*.jar app.jar

# Change ownership
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8080

# JVM options for containerized environment
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]