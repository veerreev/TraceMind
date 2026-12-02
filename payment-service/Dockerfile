
# Stage 1: Build the Spring Boot application
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy Maven configuration first for dependency caching
COPY pom.xml .

RUN mvn -B dependency:go-offline

# Copy application source code
COPY src ./src

# Package the application
# Tests are run separately because integration tests require PostgreSQL.
RUN mvn -B clean package -DskipTests


# Stage 2: Run the application
FROM eclipse-temurin:21-jre

# Install curl for Docker health checks
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Create a non-root user
RUN groupadd --system spring \
    && useradd --system --gid spring spring

# Copy only the packaged JAR from the build stage
COPY --from=build /workspace/target/*.jar app.jar

# Run as a non-root user
USER spring

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
