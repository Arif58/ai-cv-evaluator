# Stage 1: Build
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# Copy semua file
COPY . .

# Build aplikasi (pakai Maven wrapper)
RUN ./mvnw clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy hasil build dari stage 1
COPY --from=builder /app/target/*.jar app.jar

# Expose port 8080 (default Spring Boot)
EXPOSE 8080

# Jalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]
