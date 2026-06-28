FROM maven:3.9.16-eclipse-temurin-25 AS builder

WORKDIR /workspace

# Копируем весь проект
COPY . /workspace

# Собираем только credit-app-service
RUN mvn -f credit-app-service/pom.xml -DskipTests clean package

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

# Копируем собранный JAR из builder stage
COPY --from=builder /workspace/credit-app-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

