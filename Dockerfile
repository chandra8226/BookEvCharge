# ---- Build stage ----
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copy everything needed for Maven build (includes .mvn/settings.xml + maven.config)
COPY . .

RUN chmod +x mvnw && ./mvnw -B -DskipTests clean package

# ---- Run stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

