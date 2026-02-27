# =============================
# Build stage
# =============================
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# Copy Maven wrapper files first (for dependency caching)
COPY mvnw .
COPY .mvn/ .mvn/      
# Quick debug: see if files arrived (remove after testing)
RUN ls -la . && ls -la .mvn || echo "mvn files missing!"

# Fix line endings (critical if you work on Windows!)
RUN sed -i 's/\r$//' mvnw

# Make executable and download deps (offline mode for speed)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Now copy source code (changes here won't invalidate dep cache)
COPY src ./src

# Build the app
RUN ./mvnw clean package -DskipTests

# =============================
# Runtime stage (small & secure)
# =============================
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy only the built JAR
COPY --from=builder /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Run as non-root for security (optional but good practice)
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
USER appuser

ENTRYPOINT ["java", "-jar", "app.jar"]