FROM maven:3.9.16-eclipse-temurin-25 AS builder

WORKDIR /workspace

# Копируем весь проект
COPY . /workspace

# Собираем только credit-decision-service
RUN mvn -f credit-decision-service/pom.xml -DskipTests clean package

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

# Копируем собранный JAR из builder stage
COPY --from=builder /workspace/credit-decision-service/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

