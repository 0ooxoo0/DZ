# Инструкция по развёртыванию

## 1. Необходимые сервисы

| Сервис | Версия | Назначение |
|---|---|---|
| Java | 17+ | Среда выполнения |
| Maven (Mvnw) | Входит в проект | Сборка JAR |
| PostgreSQL | 14+ | Вторая база: динамические правила и статистика |
| Файл `transaction.mv.db` | Выдан банком | Основная база, только чтение |
| Telegram Bot API | Внешний сервис | Бот (необязательно) |

Каталог запуска должен содержать файл `transaction.mv.db`: приложение ищет его по пути
`jdbc:h2:file:./transaction`.

## 2. Подготовка PostgreSQL

```sql
CREATE DATABASE recommendation_rules;
CREATE USER recommendation WITH PASSWORD 'recommendation';
GRANT ALL PRIVILEGES ON DATABASE recommendation_rules TO recommendation;
```

Таблицы создавать не нужно: при старте их создаст Liquibase.

## 3. Сборка JAR

```bash
./mvnw clean package
```

На Windows:

```powershell
.\mvnw.cmd clean package
```

Результат: `target/recommendation-service-0.1.0-SNAPSHOT.jar`.
При сборке Spring-boot-maven-plugin создаёт `META-INF/build-info.properties`,
из которого `/management/info` берёт имя и версию сервиса.

## 4. Запуск приложения

```bash
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar
```

С переопределением параметров:

```bash
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar \\
  --server.port=8080 \\
  --spring.datasource.rules.url=jdbc:postgresql://db-host:5432/recommendation_rules
```

## 5. Переменные среды

Любое свойство из `application.properties` можно задать переменной среды:
точки заменяются на подчёркивания, буквы становятся заглавными.

| Свойство | Переменная среды | Пример значения |
|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:h2:file:./transaction` |
| `spring.datasource.driver-class-name` | `SPRING_DATASOURCE_DRIVER_CLASS_NAME` | `org.h2.Driver` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `sa` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | Пусто |
| `spring.datasource.hikari.read-only` | `SPRING_DATASOURCE_HIKARI_READ_ONLY` | `true` |
| `spring.datasource.rules.url` | `SPRING_DATASOURCE_RULES_URL` | `jdbc:postgresql://localhost:5432/recommendation_rules` |
| `spring.datasource.rules.driver-class-name` | `SPRING_DATASOURCE_RULES_DRIVER_CLASS_NAME` | `org.postgresql.Driver` |
| `spring.datasource.rules.username` | `SPRING_DATASOURCE_RULES_USERNAME` | `postgres` |
| `spring.datasource.rules.password` | `SPRING_DATASOURCE_RULES_PASSWORD` | `postgres` |
| `telegram.bot.enabled` | `TELEGRAM_BOT_ENABLED` | `true` |
| `telegram.bot.username` | `TELEGRAM_BOT_USERNAME` | `Reminder_12345678Bot` |
| `telegram.bot.token` | `TELEGRAM_BOT_TOKEN` | Токен от BotFather |
| `telegram.bot.proxy.host` | `TELEGRAM_BOT_PROXY_HOST` | `127.0.0.1` |
| `telegram.bot.proxy.port` | `TELEGRAM_BOT_PROXY_PORT` | `1080` |

Пример запуска только через переменные среды:

```bash
export SPRING_DATASOURCE_RULES_URL=jdbc:postgresql://localhost:5432/recommendation_rules
export SPRING_DATASOURCE_RULES_USERNAME=recommendation
export SPRING_DATASOURCE_RULES_PASSWORD=secret
export TELEGRAM_BOT_ENABLED=true
export TELEGRAM_BOT_USERNAME=Reminder_12345678Bot
export TELEGRAM_BOT_TOKEN=токен
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar
```

## 6. Схема размещения

```mermaid
flowchart LR
    User["Клиент REST"] -->|"HTTP :8080"| App["recommendation-service"]
    TG["Telegram Bot API"] <-->|"long polling"| App
    App -->|"JDBC read-only"| H2[("H2 transaction.mv.db")]
    App -->|"JPA read-write"| PG[("PostgreSQL")]
    App -->|"Liquibase при старте"| PG
```

## 7. Проверка после запуска

```bash
curl http://localhost:8080/management/info
curl http://localhost:8080/rule
curl http://localhost:8080/recommendation/cd515076-5d8a-44be-930e-8d4fcb79f42d
```

## 8. Запуск в тестовом окружении без PostgreSQL

Для локальной проверки обе базы можно поднять в памяти на H2:

```bash
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar \\
  --spring.datasource.url=jdbc:h2:mem:test;DB_CLOSE_DELAY=-1 \\
  --spring.datasource.hikari.read-only=false \\
  --spring.sql.init.mode=always \\
  --spring.sql.init.encoding=UTF-8 \\
  --spring.sql.init.schema-locations=file:./src/test/resources/schema.sql \\
  --spring.sql.init.data-locations=file:./src/test/resources/data.sql \\
  --spring.datasource.rules.url=jdbc:h2:mem:rules;DB_CLOSE_DELAY=-1 \\
  --spring.datasource.rules.driver-class-name=org.h2.Driver \\
  --spring.datasource.rules.username=sa \\
  --spring.datasource.rules.password=
```
