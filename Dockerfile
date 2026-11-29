# ==============================================================================
# Multi-Stage Dockerfile for Mail Campaign Manager (MCM)
# Stage 1: Build JAR using Eclipse Temurin JDK 17
# Stage 2: Distroless/JRE 17 runtime for security, minimal size, and high performance
# ==============================================================================

FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /workspace/app

# Copy Maven wrapper & POM first for layer caching
COPY mvnw* pom.xml ./
COPY .mvn .mvn

# Copy source code
COPY src src

# Build executable Spring Boot JAR skipping unit tests during container assembly
RUN ./mvnw clean package -DskipTests

# Stage 2: Production JRE Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Add non-root application user for production security
RUN addgroup -S mcmgroup && adduser -S mcmuser -G mcmgroup
USER mcmuser:mcmgroup

# Copy built JAR from builder stage
COPY --from=builder /workspace/app/target/*.jar app.jar

# Expose HTTP port
EXPOSE 8080

# Configure JVM memory ergonomics and run application
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
