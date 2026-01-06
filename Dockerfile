# Stage 1: Build menggunakan Maven
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml dan download dependencies (biar kena cache, jadi build lebih cepat)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code dan build jar
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run menggunakan JRE yang ringan
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy hasil build jar dari stage 1
COPY --from=build /app/target/*.jar app.jar

# Ekspos port sesuai application.properties
EXPOSE 8083

# Jalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]