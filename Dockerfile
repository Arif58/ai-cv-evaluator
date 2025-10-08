FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy pom.xml dan unduh dependency terlebih dahulu
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code dan build aplikasi
COPY src ./src
RUN mvn clean package -DskipTests


FROM eclipse-temurin:21-jdk
WORKDIR /app

# Copy hasil build dari stage sebelumnya
COPY --from=builder /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Jalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]
