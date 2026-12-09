# Recommendation Service — банк «Стар»

Сервис рекомендаций банковских продуктов: по идентификатору клиента возвращает список продуктов,
правила которых он удовлетворяет. Правила бывают двух видов: фиксированные (заданы в коде)
и динамические (хранятся в отдельной базе и добавляются через REST API).

## Стек

| Компонент | Версия / выбор |
|---|---|
| Java | 17 |
| Spring Boot | 3.2.3 |
| Сборка | Maven |
| Доступ к данным основной базы | Spring JDBC + `JdbcTemplate` |
| Доступ к данным второй базы | Spring Data JPA + Hibernate |
| Миграции второй базы | Liquibase |
| Кеширование | Caffeine |
| Базы данных | основная — H2 `READ_ONLY`, вторая — PostgreSQL |
| Тесты | JUnit 5, Mockito, AssertJ, `TestRestTemplate` |

## API

### Рекомендации

```
GET /recommendation/{user_id}
```

`200 OK`, `Content-Type: application/json`:

```json
{
  "user_id": "cd515076-5d8a-44be-930e-8d4fcb79f42d",
  "recommendations": [
    {"name": "Invest 500", "id": "147f6a0f-3b91-413b-ab99-87f081d60d5a", "text": "..."}
  ]
}
```

Если ни одно правило не выполнено, возвращается тот же объект с пустым массивом `recommendations`.

### Динамические правила

```
POST /rule
GET /rule
DELETE /rule/{id}
```

`POST /rule` принимает продукт и массив запросов, сохраняет правило во второй базе и возвращает его
с присвоенным `id`. `GET /rule` возвращает все правила в поле `data`. `DELETE /rule/{id}`
удаляет правило и возвращает `204 No Content`. Если правила с таким `id` нет, удаление ищет
правило по `product_id`: в задании путь удаления описан именно через продукт.

Тело запроса `POST /rule`:

```json
{
  "product_name": "Простой кредит",
  "product_id": "ab138afb-f3ba-4a93-b74f-0fcee86d447f",
  "product_text": "Текст рекомендации",
  "rule": [
    {"query": "USER_OF", "arguments": ["CREDIT"], "negate": true},
    {"query": "TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW", "arguments": ["DEBIT", ">"], "negate": false},
    {"query": "TRANSACTION_SUM_COMPARE", "arguments": ["DEBIT", "DEPOSIT", ">", "100000"], "negate": false}
  ]
}
```

Поддерживаются четыре типа запросов:

| Запрос | Аргументы | Смысл |
|---|---|---|
| `USER_OF` | тип продукта | у пользователя есть хотя бы одна транзакция по продукту этого типа |
| `ACTIVE_USER_OF` | тип продукта | у пользователя не меньше пяти транзакций по продукту этого типа |
| `TRANSACTION_SUM_COMPARE` | тип продукта, тип транзакции, операция, константа | сумма транзакций сравнивается с константой |
| `TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW` | тип продукта, операция | сумма пополнений сравнивается с суммой трат |

Операции сравнения: `>`, `<`, `=`, `>=`, `<=`. Правило выполняется, когда все его запросы
вернули `true`; `negate` инвертирует результат отдельного запроса.

## Конфигурация баз данных

`src/main/resources/application.properties`:

```properties
# База знаний банка: только чтение.
spring.datasource.url=jdbc:h2:file:./transaction
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.hikari.read-only=true

# Вторая база (read/write) для динамических правил.
spring.datasource.rules.url=jdbc:postgresql://localhost:5432/recommendation_rules
spring.datasource.rules.driver-class-name=org.postgresql.Driver
spring.datasource.rules.username=postgres
spring.datasource.rules.password=postgres
```

Основная база помечена `@Primary`, поэтому `JdbcTemplate` и авто-конфигурация работают именно с ней.
Схему второй базы создаёт только Liquibase (`src/main/resources/db/changelog/db.changelog-master.xml`):
таблицы `dynamic_rule`, `dynamic_rule_query` и `dynamic_rule_query_argument`.

## Кеширование

База знаний о пользователе не меняется, поэтому ответы `RecommendationRepository` кешируются
в Caffeine. Для каждого метода свой кеш, ключ составной:

| Метод | Ключ кеша |
|---|---|
| `hasProductOfType` | `user_id` + тип продукта |
| `countTransactions` | `user_id` + тип продукта |
| `sumByProductTypeAndTransactionType` | `user_id` + тип продукта + тип транзакции |

Используется паттерн get-if-absent-compute: при первом обращении значение считается через SQL
и кладётся в кеш, при повторном берётся из памяти.

## Запуск

```bash
mvn spring-boot:run
```

или

```bash
mvn clean package
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar
```

## Тесты

```bash
mvn test
```

Тесты используют in-memory H2 для обеих баз, схема и данные берутся из `src/test/resources`.
Liquibase при тестах создаёт таблицы второй базы, поэтому отдельный PostgreSQL не нужен:
31 тест, включая сквозные вызовы REST-методов через `TestRestTemplate`.

## Проверка работы

Для запуска без выданного файла базы есть тестовая схема и данные:

```bash
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar \
  --spring.datasource.url=jdbc:h2:file:./runtime/transaction \
  --spring.sql.init.mode=always \
  --spring.sql.init.schema-locations=file:./src/test/resources/schema.sql \
  --spring.sql.init.data-locations=file:./src/test/resources/data.sql

curl http://localhost:8080/recommendation/cd515076-5d8a-44be-930e-8d4fcb79f42d
```

Проверено на пользователях из задания: `cd515076-...-8d4fcb79f42d` даёт «Invest 500»,
`d4a4d619-...-76c49409546b` даёт «Top Saving», `1f9b149c-...-16bea229b71a` даёт «Простой кредит»,
несуществующий пользователь даёт пустой массив рекомендаций,
некорректный UUID даёт `400 Bad Request`.

## Структура проекта

```
src/main/java/com/starbank/recommendation
├── config       DataSourceConfig — две базы, JPA и Liquibase
├── controller   REST-контроллер рекомендаций
├── service      RecommendationService — опрос всех наборов правил
├── rule         интерфейс RecommendationRuleSet и три реализации (@Component)
├── repository   RecommendationRepository — SQL через JdbcTemplate и кеши
├── dynamic      динамические правила: entity, repository, service, controller,
│                evaluation, dto, query
├── domain       перечисления ProductType, TransactionType
└── dto          RecommendationDto, RecommendationResponse
```


## Телеграм-бот

Бот выдаёт рекомендации по имени и фамилии клиента. Он выключен по умолчанию: чтобы включить,
задайте переменные окружения `TELEGRAM_BOT_ENABLED=true`, `TELEGRAM_BOT_USERNAME` и `TELEGRAM_BOT_TOKEN`.

Протокол работы:

- при первом обращении (`/start`) бот присылает приветствие и справку;
- команда `/recommend Имя Фамилия` возвращает «Здравствуйте <Имя Фамилия>»,
  секцию «Новые продукты для вас:» и список продуктов с маркерами;
- если пользователь не найден или таких пользователей несколько, бот отвечает
  «Пользователь не найден».

## Статистика срабатываний правил

Каждое сработавшее динамическое правило увеличивает свой счётчик на единицу. Инкремент
выполняется одним SQL-запросом (`update ... set count = count + 1`), поэтому параллельные
запросы не теряют срабатывания. Статистика удаляется вместе с правилом.

```
GET /rule/stats
```

```json
{
  "stats": [
    {"rule_id": "b381f132-350c-4a23-96d7-b3656dfccb4d", "count": "1"}
  ]
}
```

Правила без срабатываний тоже попадают в ответ со значением `"0"`.

## Служебные методы

```
GET  /management/info
POST /management/clear-caches
```

`GET /management/info` возвращает имя и версию сервиса из `pom.xml`:

```json
{"name": "recommendation-service", "version": "0.1.0-SNAPSHOT"}
```

`POST /management/clear-caches` очищает все кеши рекомендаций, после чего следующие запросы
снова идут в базу. Запрос без тела.

## Документация

| Документ | Содержание |
|---|---|
| [docs/00-project-brief.md](docs/00-project-brief.md) | краткое содержание проекта |
| [docs/01-requirements.md](docs/01-requirements.md) | формализованное задание: user story и NFR |
| [docs/02-traceability.md](docs/02-traceability.md) | таблица трейсинга требований |
| [docs/03-architecture.md](docs/03-architecture.md) | диаграмма компонентов и классов |
| [docs/04-activity-diagram.md](docs/04-activity-diagram.md) | диаграмма поведения |
| [docs/05-api.yaml](docs/05-api.yaml) | спецификация REST API (OpenAPI 3) |
| [docs/06-deployment.md](docs/06-deployment.md) | требования по развёртыванию, диаграмма размещения |
| [docs/07-git-workflow.md](docs/07-git-workflow.md) | ветки, задачи, порядок работы |

## Автор

Dmitriy — d.sherin@list.ru, [github.com/0ooxoo0/DZ](https://github.com/0ooxoo0/DZ)
