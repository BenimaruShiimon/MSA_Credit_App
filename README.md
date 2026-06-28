# 🎯 Rabbit Kafka App - Микросервисное приложение для обработки кредитных заявок

[![Java Version](https://img.shields.io/badge/Java-25-blue.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9.16-red.svg)](https://maven.apache.org/)

Распределённая система для обработки заявок на кредит с использованием Apache Kafka для асинхронной коммуникации и RabbitMQ для отправки решений. Приложение демонстрирует современные подходы к микросервисной архитектуре на Spring Boot.

---

## 📋 Содержание

- [Архитектура](#архитектура)
- [Компоненты](#компоненты)
- [Требования](#требования)
- [Структура проекта](#структура-проекта)
- [Установка](#установка)
- [Запуск](#запуск)
- [API](#api)
- [Примеры использования](#примеры-использования)
- [Конфигурация](#конфигурация)
- [Разработка](#разработка)

---

## 🏗️ Архитектура

Приложение состоит из двух основных микросервисов:

```
┌─────────────────────────────────────────────────────────────────┐
│                     Client / REST API                           │
└────────────────────┬────────────────────────────────────────────┘
                     │
        ┌────────────▼──────────────┐
        │  Credit App Service       │
        │  (Port: 8081)             │
        │  - Получение заявок       │
        │  - Сохранение в БД        │
        │  - Отправка в Kafka       │
        └────────────┬──────────────┘
                     │
                ┌────▼─────────────────────────────────────┐
                │         Apache Kafka Topic               │
                │      "loan-app-created"                 │
                └────┬──────────────────────────────────────┘
                     │
        ┌────────────▼──────────────┐
        │ Credit Decision Service   │
        │ (Port: 8082)              │
        │ - Анализ заявки           │
        │ - Вынесение решения       │
        │ - Отправка в RabbitMQ     │
        └────────────┬──────────────┘
                     │
        ┌────────────▼──────────────┐
        │      RabbitMQ Queue       │
        │                           │
        └────────────┬──────────────┘
                     │
        ┌────────────▼──────────────┐
        │  Credit App Service       │
        │  (RabbitMQ Listener)      │
        │  - Обновление статуса     │
        │  - Сохранение решения     │
        └───────────────────────────┘
```

**Поток данных:**
1. **Client** отправляет POST запрос с заявкой на кредит
2. **Credit App Service** сохраняет заявку в PostgreSQL и публикует событие в Kafka
3. **Credit Decision Service** читает событие из Kafka и анализирует заявку
4. **Credit Decision Service** публикует решение (APPROVED/REJECTED) в RabbitMQ
5. **Credit App Service** получает решение из RabbitMQ и обновляет статус в БД
6. **Client** может запросить статус заявки через GET запрос

---

## 🔧 Компоненты

### Credit App Service
**Основной сервис для управления заявками на кредит**

- **Язык:** Java 25
- **Порт:** 8081
- **Функции:**
  - Прием заявок через REST API
  - Сохранение заявок в PostgreSQL
  - Публикация событий в Kafka
  - Получение решений из RabbitMQ
  - Обновление статуса заявок

### Credit Decision Service
**Сервис для принятия решений по кредитным заявкам**

- **Язык:** Java 25
- **Порт:** 8082
- **Функции:**
  - Подписка на события Kafka
  - Анализ заявок (creditScore, DTI ratio)
  - Вынесение решений (APPROVED/REJECTED)
  - Публикация решений в RabbitMQ

### Инфраструктура
- **PostgreSQL 16** - основная БД
- **Apache Kafka 3.8.0** - асинхронная коммуникация между сервисами
- **RabbitMQ 3.13** - доставка решений и уведомлений

---

## 📦 Требования

- **Java:** 25+
- **Maven:** 3.9.16+
- **Docker:** 20.10+ (для контейнеризации)
- **Docker Compose:** 1.29+ (для оркестрации)

---

## 📁 Структура проекта

```
rabbit-kafka-app/
├── README.md                           # Этот файл
├── pom.xml                             # Родительский POM
├── docker-compose.yml                  # Конфигурация сервисов инфраструктуры
├── .java-version                       # Версия Java (25)
├── requests.http                       # HTTP примеры запросов
│
├── credit-app-service/                 # Микросервис управления заявками
│   ├── pom.xml                         # Зависимости сервиса
│   ├── src/main/java/com/example/creditappservice/
│   │   ├── CreditAppServiceApplication.java      # Entry point
│   │   ├── config/
│   │   │   ├── KafkaProducerConfig.java          # Конфигурация Kafka producer
│   │   │   └── RabbitMQConfig.java               # Конфигурация RabbitMQ
│   │   ├── controller/
│   │   │   └── LoanAppController.java            # REST контроллер
│   │   ├── dto/
│   │   │   ├── LoanAppRequest.java               # DTO запроса
│   │   │   └── LoanAppResponse.java              # DTO ответа
│   │   ├── event/
│   │   │   ├── LoanAppCreatedEvent.java          # Событие создания заявки
│   │   │   └── LoanDecEvent.java                 # Событие решения
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java       # Обработка исключений
│   │   │   └── LoanAppNFE.java                   # Исключение "заявка не найдена"
│   │   ├── kafka/
│   │   │   └── LoanAppEventProducer.java         # Отправка событий в Kafka
│   │   ├── model/
│   │   │   ├── CreditApprovalStatus.java         # Enum статусов
│   │   │   └── LoanApp.java                      # Entity заявки
│   │   ├── rabbit/
│   │   │   └── LoanDecEventListener.java         # Слушатель RabbitMQ
│   │   ├── repository/
│   │   │   └── LoanAppRepository.java            # JPA репозиторий
│   │   └── service/
│   │       └── LoanAppService.java               # Бизнес логика
│   └── src/main/resources/
│       ├── application.yaml                      # Конфигурация приложения
│       ├── db/migration/
│       │   └── V1__init_create_applications.sql  # Flyway миграция БД
│
├── credit-decision-service/            # Микросервис принятия решений
│   ├── pom.xml                         # Зависимости сервиса
│   └── src/main/java/com/example/creditdecisionservice/
│       ├── CreditDecisionServiceApplication.java # Entry point
│       ├── config/
│       │   └── KafkaConsumerConfig.java          # Конфигурация Kafka consumer
│       ├── event/
│       │   ├── LoanAppCreatedEvent.java          # DTO события из Kafka
│       │   └── LoanDecisionEvent.java            # DTO решения в RabbitMQ
│       ├── kafka/
│       │   └── LoanAppEventListener.java         # Слушатель Kafka
│       ├── model/
│       │   └── DesStatus.java                    # Enum статусов решений
│       ├── rabbit/
│       │   └── LoanDecisionEventProducer.java    # Отправка решений в RabbitMQ
│       └── service/
│           └── LoanDecisionService.java          # Логика анализа и решений
│
└── .mvn/wrapper/                       # Maven wrapper для локальной сборки
```

---

## 🚀 Установка

### 1. Клонирование репозитория

```bash
git clone <repository-url>
cd rabbit-kafka-app
```

### 2. Проверка версии Java

```bash
java -version
# Должна быть Java 25+
```

Используйте SDKMAN или jenv для установки нужной версии:

```bash
# С SDKMAN
sdk install java 25.0.1-oracle
sdk use java 25.0.1-oracle

# Или с jenv
jenv add /path/to/java-25
jenv local 25
```

### 3. Сборка проекта

```bash
# Полная сборка
./mvnw clean package

# Или с пропуском тестов (быстрее)
./mvnw clean package -DskipTests

# Сборка только определённого модуля
./mvnw clean package -pl credit-app-service -DskipTests
```

---

## 🏃 Запуск

### Вариант 1: Docker Compose (рекомендуется)

```bash
# Запуск всех сервисов (PostgreSQL, RabbitMQ, Kafka, и др.)
docker-compose up -d

# Проверка статуса
docker-compose ps

# Просмотр логов
docker-compose logs -f

# Остановка сервисов
docker-compose down
```

### Вариант 2: Локальный запуск с сервисами в Docker

```bash
# 1. Запустить инфраструктуру (Postgres, RabbitMQ, Kafka)
docker-compose up -d postgres rabbitmq kafka

# 2. В отдельных терминалах запустить сервисы
# Терминал 1: Credit App Service
cd credit-app-service
./mvnw spring-boot:run

# Терминал 2: Credit Decision Service
cd credit-decision-service
./mvnw spring-boot:run
```

### Вариант 3: IDE запуск

1. Откройте проект в IntelliJ IDEA
2. Запустите Docker Compose из IDE
3. Нажмите на зеленый треугольник рядом с `@SpringBootApplication` в основных классах

---

## 🔌 API

### Credit App Service (Port: 8081)

#### POST - Создать заявку на кредит

```http
POST /api/loan-app
Content-Type: application/json

{
  "amount": 50000.00,
  "termMonths": 24,
  "creditScore": 750,
  "income": 5000.00,
  "currentDebtLoad": 500.00
}
```

**Параметры:**
- `amount` (BigDecimal) - сумма кредита
- `termMonths` (Integer) - срок в месяцах (минимум 1)
- `creditScore` (Integer) - кредитный рейтинг (минимум 570)
- `income` (BigDecimal) - ежемесячный доход
- `currentDebtLoad` (BigDecimal) - текущие кредитные обязательства

**Ответ (201 Created):**
```json
{
  "id": 1,
  "status": "IN_PROGRESS"
}
```

#### GET - Получить статус заявки

```http
GET /api/loan-app/{id}
```

**Ответ (200 OK):**
```json
{
  "id": 1,
  "status": "APPROVED"
}
```

**Возможные статусы:**
- `IN_PROGRESS` - заявка обрабатывается
- `APPROVED` - заявка одобрена
- `REJECTED` - заявка отклонена

---

## 💡 Примеры использования

### Пример 1: Создание и получение статуса заявки

```bash
# 1. Создать заявку
curl -X POST http://localhost:8081/api/loan-app \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 75000.00,
    "termMonths": 36,
    "creditScore": 700,
    "income": 6000.00,
    "currentDebtLoad": 800.00
  }'

# Ответ: {"id": 1, "status": "IN_PROGRESS"}

# 2. Подождите 2-3 секунды (время обработки решением)

# 3. Получить статус
curl http://localhost:8081/api/loan-app/1

# Ответ: {"id": 1, "status": "APPROVED"} или "REJECTED"
```

### Пример 2: Использование requests.http файла

Откройте файл `requests.http` в IntelliJ IDEA и нажмите на "Send Request":

```
### Создать новую заявку на кредит
POST http://localhost:8081/api/loan-app
Content-Type: application/json

{
  "amount": 50000.00,
  "termMonths": 24,
  "creditScore": 750,
  "income": 5000.00,
  "currentDebtLoad": 500.00
}

### Получить статус заявки на кредит по ID
GET http://localhost:8081/api/loan-app/1
```

### Пример 3: Мониторинг сообщений Kafka

```bash
# Просмотр сообщений в топике Kafka
docker-compose exec kafka kafka-console-consumer.sh \
  --bootstrap-server kafka:9092 \
  --topic loan-app-created \
  --from-beginning
```

---

## ⚙️ Конфигурация

### Переменные окружения

Переопределите переменные в `docker-compose.yml` или `application.yaml`:

#### Credit App Service (`credit-app-service/src/main/resources/application.yaml`)

```yaml
spring:
  application:
    name: credit-app-service
  
  datasource:
    url: jdbc:postgresql://localhost:5432/credit_app
    username: credit_user
    password: credit_pass
  
  kafka:
    bootstrap-servers: localhost:9092
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

server:
  port: 8081
```

#### Credit Decision Service (`credit-decision-service/src/main/resources/application.yaml`)

```yaml
spring:
  application:
    name: credit-decision-service
  
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: credit-decision-service
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

server:
  port: 8082
```

---

## 🛠️ Разработка

### Структура ветвления Git

```
main (production)
  ├── develop
  │   ├── feature/loan-validation
  │   ├── feature/kafka-integration
  │   └── feature/rabbitmq-integration
```

### Как добавить новую функцию

1. Создайте ветку от `develop`:
   ```bash
   git checkout develop
   git pull
   git checkout -b feature/your-feature-name
   ```

2. Внесите изменения

3. Создайте Pull Request с описанием

### Запуск тестов

```bash
# Все тесты
./mvnw test

# Только для одного модуля
./mvnw test -pl credit-app-service

# С покрытием
./mvnw jacoco:report
```

### Логирование и отладка

Включите DEBUG логирование в `application.yaml`:

```yaml
logging:
  level:
    root: INFO
    com.example: DEBUG
    org.springframework.kafka: DEBUG
    org.springframework.amqp: DEBUG
```

---

## 📊 Показатели и мониторинг

### Actuator endpoints

```bash
# Статус приложения
curl http://localhost:8081/actuator/health

# Информация приложения
curl http://localhost:8081/actuator/info

# Метрики
curl http://localhost:8081/actuator/metrics
```

### RabbitMQ UI

Откройте в браузере: `http://localhost:15672`
- Username: `guest`
- Password: `guest`

### Kafka UI (опционально)

Если установлен Kafka UI:
```bash
docker run -it -p 8080:8080 \
  -e KAFKA_CLUSTERS_0_NAME=local \
  -e KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS=kafka:9092 \
  provectuslabs/kafka-ui
```

---

## 🐛 Решение проблем

### Проблема: "Connection refused" для базы данных

**Решение:**
```bash
# Убедитесь, что Docker Compose сервисы запущены
docker-compose ps

# Перезапустите сервисы
docker-compose restart postgres
```

### Проблема: Kafka не видит сообщения

**Решение:**
```bash
# Проверьте, что топик создан
docker-compose exec kafka kafka-topics.sh \
  --bootstrap-server localhost:9092 \
  --list

# Создайте топик вручную если не существует
docker-compose exec kafka kafka-topics.sh \
  --bootstrap-server localhost:9092 \
  --create \
  --topic loan-app-created \
  --partitions 1 \
  --replication-factor 1
```

### Проблема: Spring Boot приложение не стартует

**Решение:**
```bash
# Очистите кэш Maven
./mvnw clean

# Пересоберите проект
./mvnw package -DskipTests

# Запустите с debug логами
./mvnw spring-boot:run -Dspring-boot.run.arguments="--debug"
```



## 👨‍💻 Разработчикам

Для вопросов и предложений создавайте Issues на GitHub.

**Благодарим за внимание к проекту! 🚀**

**Автор проекта:** [Лефтеров Авраам Андреевич]
