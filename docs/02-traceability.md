# Таблица отслеживания статуса реализации требований

Каждая User story и каждое нефункциональное требование привязаны к задаче трекера
и к коду, который её реализует.

| ID | Задача | Ветка | Реализация |
|---|---|---|---|
| US-01 | [#3](https://github.com/0ooxoo0/DZ/issues/3) | `feature/recommendation-rules` | `RecommendationController`, `RecommendationService` |
| US-02 | [#5](https://github.com/0ooxoo0/DZ/issues/5) | `feature/recommendation-rules` | `RecommendationService.getRecommendations` |
| US-03 | [#5](https://github.com/0ooxoo0/DZ/issues/5) | `feature/rest-api` | `RecommendationController.parseUserId` |
| US-04 | [#9](https://github.com/0ooxoo0/DZ/issues/9) | `feature/telegram-bot-and-stats` | `RecommendationBotService`, `RecommendationTelegramBot` |
| US-05 | [#9](https://github.com/0ooxoo0/DZ/issues/9) | `feature/telegram-bot-and-stats` | `RecommendationBotService.greeting` |
| US-06 | [#7](https://github.com/0ooxoo0/DZ/issues/7) | `feature/dynamic-rules` | `RuleController.create`, `DynamicRuleService.create` |
| US-07 | [#7](https://github.com/0ooxoo0/DZ/issues/7) | `feature/dynamic-rules` | `RuleController.delete`, `DynamicRuleService.delete` |
| US-08 | [#7](https://github.com/0ooxoo0/DZ/issues/7) | `feature/dynamic-rules` | `RuleController.findAll` |
| US-09 | [#10](https://github.com/0ooxoo0/DZ/issues/10) | `feature/telegram-bot-and-stats` | `RuleController.getStatistics`, `RuleStatisticService` |
| US-10 | [#10](https://github.com/0ooxoo0/DZ/issues/10) | `feature/telegram-bot-and-stats` | `DynamicRuleService.delete`, каскад `fk_rule_statistic_rule` |
| US-11 | [#11](https://github.com/0ooxoo0/DZ/issues/11) | `feature/telegram-bot-and-stats` | `ManagementController.info`, `ServiceInfoProvider` |
| US-12 | [#11](https://github.com/0ooxoo0/DZ/issues/11) | `feature/telegram-bot-and-stats` | `ManagementController.clearCaches` |
| NFR-01 | [#3](https://github.com/0ooxoo0/DZ/issues/3) | `feature/project-setup` | `pom.xml` |
| NFR-02 | [#3](https://github.com/0ooxoo0/DZ/issues/3) | `feature/project-setup` | `application.properties`, `defaultDataSource` |
| NFR-03 | [#6](https://github.com/0ooxoo0/DZ/issues/6) | `feature/dynamic-rules` | `DynamicRule`, `DynamicRuleQuery`, `RuleStatistic` |
| NFR-04 | [#6](https://github.com/0ooxoo0/DZ/issues/6) | `feature/dynamic-rules` | `db/changelog/db.changelog-master.xml` |
| NFR-05 | [#8](https://github.com/0ooxoo0/DZ/issues/8) | `feature/telegram-bot-and-stats` | кеши Caffeine в `RecommendationRepository` |
| NFR-06 | [#14](https://github.com/0ooxoo0/DZ/issues/14) | `feature/rest-api` | `ApiExceptionHandler` |
| NFR-07 | [#10](https://github.com/0ooxoo0/DZ/issues/10) | `feature/telegram-bot-and-stats` | `RuleStatisticRepository.incrementByRuleId` |
| NFR-08 | [#9](https://github.com/0ooxoo0/DZ/issues/9) | `feature/telegram-bot-and-stats` | `TelegramBotConfiguration.registerBot` |
| NFR-09 | [#12](https://github.com/0ooxoo0/DZ/issues/12) | `feature/telegram-bot-and-stats` | `pom.xml`, тесты в `src/test` |
| NFR-10 | [#13](https://github.com/0ooxoo0/DZ/issues/13) | `main` | Javadoc и форматирование всего кода |

## Список задач

| # | Задача | Статус |
|---|---|---|
| 1 | Каркас проекта и подключение базы банка | Done |
| 2 | REST-метод рекомендаций с валидацией идентификатора | Done |
| 3 | Статические правила Invest 500, Top Saving, Простой кредит | Done |
| 4 | Обработка ошибок API | Done |
| 5 | Вторая база и сущности динамических правил | Done |
| 6 | Миграции Liquibase | Done |
| 7 | Создание динамического правила | Done |
| 8 | Удаление динамического правила | Done |
| 9 | Список динамических правил | Done |
| 10 | Вычисление динамических правил | Done |
| 11 | Кеширование запросов к базе знаний | Done |
| 12 | Сквозные тесты правил и API | Done |
| 13 | Телеграм-бот | Done |
| 14 | Статистика срабатываний правил | Done |
| 15 | Служебные методы управления | Done |
| 16 | Тест сброса кешей | Done |
| 17 | Полный прогон тестов | Done |
| 18 | Документация и оформление | Done |
