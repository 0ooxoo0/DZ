# Recommendation Service — банк «Стар»

Сервис рекомендаций банковских продуктов: по клиенту возвращает список продуктов,
правила которых он удовлетворяет. Работает через REST API и Telegram-бота.

| Параметр | Значение |
|---|---|
| Название | Recommendation Service |
| Стек | Java 17, Spring Boot 3.2.3, Maven, Spring JDBC, Spring Data JPA, Liquibase, Caffeine, PostgreSQL, H2, Telegram Bots |
| Тесты | 44, `./mvnw clean verify` |

## Документация

| Раздел | Ссылка |
|---|---|
| Требования и варианты использования | [docs/01-requirements.md](docs/01-requirements.md) |
| Трассировка требований | [docs/02-traceability.md](docs/02-traceability.md) |
| Архитектура | [docs/03-architecture.md](docs/03-architecture.md) |
| Диаграмма деятельности | [docs/04-activity-diagram.md](docs/04-activity-diagram.md) |
| REST API (OpenAPI) | [docs/05-api.yaml](docs/05-api.yaml) |
| Инструкция по развёртыванию | [docs/06-deployment.md](docs/06-deployment.md) |
| Git-процесс | [docs/07-git-workflow.md](docs/07-git-workflow.md) |

## Вики

Полная документация также собрана в вики: https://github.com/0ooxoo0/DZ/wiki

## Быстрый старт

```bash
./mvnw clean package
java -jar target/recommendation-service-0.1.0-SNAPSHOT.jar
```

Минимум переменных среды для рабочей среды: `SPRING_DATASOURCE_RULES_URL`,
`SPRING_DATASOURCE_RULES_USERNAME`, `SPRING_DATASOURCE_RULES_PASSWORD`.
Подробнее — в [инструкции по развёртыванию](docs/06-deployment.md).

## Эндпоинты

| Метод | Путь | Назначение |
|---|---|---|
| GET | `/recommendation/{user_id}` | Рекомендации клиента |
| POST | `/rule` | Создать динамическое правило |
| GET | `/rule` | Все динамические правила |
| DELETE | `/rule/{id}` | Удалить правило |
| GET | `/rule/stats` | Статистика срабатываний |
| POST | `/management/clear-caches` | Сбросить кеши |
| GET | `/management/info` | Имя и версия сервиса |

## Структура

```
src/main/java/com/starbank/recommendation
├── bot          Telegram-бот и поиск клиента по имени
├── config       две базы, JPA, Liquibase
├── controller   REST-контроллер рекомендаций
├── domain       перечисления типов
├── dto          DTO рекомендаций
├── dynamic      динамические правила: entity, repository, service, controller, evaluation
├── management   /management/info и /management/clear-caches
├── repository   JdbcTemplate и кеши Caffeine
├── rule         статические правила Invest 500, Top Saving, Простой кредит
└── service      сбор рекомендаций
```

## Автор

Dmitriy — d.sherin@list.ru, [github.com/0ooxoo0/DZ](https://github.com/0ooxoo0/DZ)
