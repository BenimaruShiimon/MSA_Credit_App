# 🚀 Гайд по развёртыванию приложения

## Быстрый старт (одна команда)

```bash
# Перейти в корень проекта
cd /Users/avraamlefterov/IdeaProjects/rabbit-kafka-app

# Запустить всё одной командой
docker-compose up --build
```

Это всё! Приложение будет доступно за 1-2 минуты.

---

## Что происходит?

```
docker-compose up --build
    ↓
1. Сборка Docker образов для обоих сервисов (Maven + Java)
    ├── credit-app-service
    └── credit-decision-service
    ↓
2. Запуск инфраструктуры
    ├── PostgreSQL (порт 5432)
    ├── RabbitMQ (порт 5672, UI на 15672)
    └── Kafka (порт 9092)
    ↓
3. Запуск микросервисов
    ├── Credit App Service (http://localhost:8081)
    └── Credit Decision Service (http://localhost:8082)
    ↓
4. Приложение готово к использованию! ✅
```

---

## Команды управления

### Запуск в фоне

```bash
docker-compose up -d --build
```

### Просмотр логов

```bash
# Все сервисы
docker-compose logs -f

# Только одного сервиса
docker-compose logs -f credit-app-service

# Последние 100 строк
docker-compose logs --tail=100
```

### Остановка

```bash
# Остановить (можно перезапустить)
docker-compose stop

# Полное удаление (включая volumes)
docker-compose down -v
```

### Перезапуск одного сервиса

```bash
docker-compose restart credit-app-service
```

### Статус сервисов

```bash
docker-compose ps
```

---

## Проверка работоспособности

### 1. Проверить health endpoints

```bash
# Credit App Service
curl http://localhost:8081/actuator/health

# Credit Decision Service
curl http://localhost:8082/actuator/health

# Ответ должен быть:
# {"status":"UP"}
```

### 2. Создать заявку на кредит

```bash
curl -X POST http://localhost:8081/api/loan-app \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 50000.00,
    "termMonths": 24,
    "creditScore": 750,
    "income": 5000.00,
    "currentDebtLoad": 500.00
  }'

# Ответ: {"id": 1, "status": "IN_PROGRESS"}
```

### 3. Подождать 2-3 секунды

### 4. Получить статус

```bash
curl http://localhost:8081/api/loan-app/1

# Ответ: {"id": 1, "status": "APPROVED"} или "REJECTED"
```

---

## Доступ к сервисам

| Сервис | URL | Назначение |
|--------|-----|-----------|
| Credit App Service | http://localhost:8081 | API для заявок |
| Credit Decision Service | http://localhost:8082 | API (Actuator только) |
| RabbitMQ UI | http://localhost:15672 | Управление очередями |
| PostgreSQL | localhost:5432 | База данных |
| Kafka | localhost:9092 | Message broker |

**Credentials RabbitMQ:**
- Username: `guest`
- Password: `guest`

---

## Проблемы и решения

### ❌ "Port 8081 already in use"

**Решение:**
```bash
# Вариант 1: Остановить старые контейнеры
docker-compose down

# Вариант 2: Изменить порт в docker-compose.yml
# Поменяйте "8081:8081" на "8083:8081"
```

### ❌ "Kafka connection refused"

**Решение:**
```bash
# Перезапустить Kafka
docker-compose restart kafka

# Или полностью пересоздать
docker-compose down -v
docker-compose up --build
```

### ❌ "PostgreSQL healthcheck failed"

**Решение:**
```bash
# Дождитесь запуска (может занять 30 сек)
docker-compose logs postgres

# Или полностью очистить
docker volume rm rabbit-kafka-app_postgres_data
docker-compose up --build
```

### ❌ Приложение не отвечает после запуска

**Решение:**
```bash
# Проверить логи сборки
docker-compose logs credit-app-service

# Пересоздать образы (без кэша)
docker-compose build --no-cache
docker-compose up
```

---

## Мониторинг

### Просмотр использования ресурсов

```bash
docker stats
```

### Проверить образы

```bash
docker images | grep credit
```

### Удалить старые образы

```bash
docker image prune -a
```

---

## Разработка (Hot Reload)

Если нужен быстрый перезапуск после изменений кода:

```bash
# 1. Пересобрать образ
docker-compose build credit-app-service

# 2. Перезапустить сервис
docker-compose up --no-deps -d credit-app-service

# 3. Просмотреть логи
docker-compose logs -f credit-app-service
```

---

## Продакшн деплой

### Перед деплоем

1. **Проверить переменные окружения:**
   ```bash
   # В docker-compose.yml установить реальные credentials
   SPRING_DATASOURCE_PASSWORD: your-production-password
   SPRING_RABBITMQ_PASSWORD: your-rabbitmq-password
   ```

2. **Настроить volumes:**
   ```yaml
   postgres:
     volumes:
       - /data/postgres:/var/lib/postgresql/data
   ```

3. **Настроить сетевые параметры:**
   ```bash
   # Экспортировать только нужные порты
   # Использовать reverse proxy (nginx)
   ```

### Развёртывание

```bash
# Production режим
docker-compose -f docker-compose.yml up -d

# С логированием в файл
docker-compose logs > /var/log/credit-app.log &
```

---

## Дополнительные команды

### Подключиться к контейнеру

```bash
# В контейнер приложения
docker-compose exec credit-app-service /bin/sh

# В контейнер БД
docker-compose exec postgres psql -U credit_user -d credit_app
```

### Посмотреть переменные окружения

```bash
docker-compose exec credit-app-service env
```

### Перестроить конкретный сервис

```bash
docker-compose build --no-cache credit-app-service
```

---

## Очистка

### Удалить всё связанное с проектом

```bash
# Полная очистка (осторожно!)
docker-compose down -v
docker image rm rabbit-kafka-app_credit-app-service rabbit-kafka-app_credit-decision-service
```

---

## Полезные ссылки

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Reference](https://docs.docker.com/compose/compose-file/)
- [Spring Boot Docker Best Practices](https://spring.io/guides/gs/spring-boot-docker/)

---

**Happy Deploying! 🎉**

