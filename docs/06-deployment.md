# Развёртывание

## 1. Требования к окружению

| Компонент | Требование |
|---|---|
| Java | 17+ |
| Maven | 3.8+ |
| Основная база | файл `transaction.mv.db`, H2, режим только для чтения |
| Вторая база | PostgreSQL 14+ |
| Порты | 8080 для приложения, 5432 для PostgreSQL |

## 2. Подготовка PostgreSQL

```sql
CREATE DATABASE recommendation_rules;
CREATE USER recommendation WITH PASSWORD 'recommendation';
GRANT ALL PRIVILEGES ON DATABASE recommendation_rules TO recommendation;
```

Таблицы создавать вручную не нужно: при старте приложения их создаст Liquibase
(`src/main/resources/db/changelog/db.changelog-master.xml`).

## 3. Конфигурация приложения

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:file:./transaction
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.hikari.read-only=true

spring.datasource.rules.url=jdbc:postgresql://localhost:5432/recommendation_rules
spring.datasource.rules.driver-class-name=org.postgresql.Driver
spring.datasource.rules.username=postgres
spring.datasource.rules.password=postgres
```

Параметры можно переопределить переменными окружения или аргументами запуска:

```bash
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar \\
  --spring.datasource.rules.url=jdbc:postgresql://db:5432/recommendation_rules \\
  --spring.datasource.rules.username=recommendation \\
  --spring.datasource.rules.password=secret
```

## 4. Сборка и запуск

```bash
mvn clean verify
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar
```

## 5. Проверка после запуска

```bash
curl http://localhost:8080/recommendation/cd515076-5d8a-44be-930e-8d4fcb79f42d

curl -X POST http://localhost:8080/rule \\
  -H "Content-Type: application/json" \\
  -d @rule.json

curl http://localhost:8080/rule
```

## 6. Схема размещения

```mermaid
flowchart LR
    User[Сотрудник банка] -->|HTTP| App[recommendation-service :8080]
    App -->|JDBC, read-only| H2[(H2 transaction.mv.db)]
    App -->|JPA, read-write| PG[(PostgreSQL recommendation_rules)]
    App -->|Liquibase при старте| PG
```

## 7. Запуск в тестах

Тесты не требуют PostgreSQL: обе базы поднимаются как in-memory H2, схема второй базы
создаётся Liquibase, данные основной базы берутся из `src/test/resources/data.sql`.
