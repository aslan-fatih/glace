# --- Build Stage ---
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY mvnw .
COPY mvnw.cmd .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -q
COPY src ./src
RUN ./mvnw clean package -DskipTests -q

# --- Runtime Stage ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S glace && adduser -S glace -G glace
COPY --from=builder /app/target/*.jar app.jar
RUN chown glace:glace app.jar
USER glace
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
