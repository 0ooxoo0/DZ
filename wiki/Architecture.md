# Архитектура приложения

## 1. Диаграмма компонентов

```mermaid
flowchart TB
    Manager(("Менеджер"))
    User(("Пользователь"))
    ExtSys(("Внешняя система"))
    Telegram[/"Telegram Bot API"/]

    subgraph App["Recommendation Service (Spring Boot)"]
        RC["RecommendationController"]
        RuleC["RuleController"]
        MgmtC["ManagementController"]
        Bot["RecommendationTelegramBot"]

        RS["RecommendationService"]
        DRS["DynamicRuleService"]
        Stats["RuleStatisticService"]
        Eval["DynamicRuleEvaluator"]
        BotSvc["RecommendationBotService"]

        RuleSets["RecommendationRuleSet<br/>Invest500 / TopSaving / SimpleCredit"]
        Repo["RecommendationRepository<br/>+ Caffeine"]
        RuleRepo["DynamicRuleRepository"]
        StatRepo["RuleStatisticRepository"]
        UserRepo["UserLookupRepository"]
        InfoProv["ServiceInfoProvider"]
    end

    BankDB[("H2<br/>transaction.mv.db<br/>read-only")]
    RulesDB[("PostgreSQL<br/>dynamic rules")]

    Manager -->|"POST/GET/DELETE /rule<br/>GET /rule/stats"| RuleC
    User -->|"GET /recommendation/{user_id}"| RC
    User -->|"сообщения"| Telegram
    Telegram -->|"long polling"| Bot
    ExtSys -->|"GET /management/info<br/>POST /management/clear-caches"| MgmtC

    RC --> RS
    RuleC --> DRS
    RuleC --> Stats
    MgmtC --> InfoProv
    MgmtC --> Repo
    Bot --> BotSvc
    BotSvc --> UserRepo
    BotSvc --> RS

    RS --> RuleSets
    RS --> Eval
    RS --> RuleRepo
    RS --> Stats
    RuleSets --> Repo
    Eval --> Repo
    DRS --> RuleRepo
    DRS --> StatRepo
    Stats --> StatRepo
    InfoProv -->|"build-info"| InfoProv

    Repo -->|"JDBC"| BankDB
    UserRepo -->|"JDBC"| BankDB
    RuleRepo -->|"JPA"| RulesDB
    StatRepo -->|"JPA"| RulesDB
```

## 2. Внешние системы

| Система | Направление | Назначение |
|---|---|---|
| H2 `transaction.mv.db` | Исходящий вызов из приложения | Данные о клиентах, продуктах и транзакциях, только чтение |
| PostgreSQL | Исходящий вызов из приложения | Хранение динамических правил и статистики, чтение и запись |
| Telegram Bot API | Исходящий вызов из приложения | Получение сообщений и отправка ответов |
| Клиенты REST | Входящий вызов | Менеджер, пользователь, внешняя система |

## 3. Слои и ответственность

| Слой | Классы | Что делает |
|---|---|---|
| Контроллеры | `RecommendationController`, `RuleController`, `ManagementController` | Принимают HTTP-запросы, валидируют вход, отдают ответы |
| Сервисы | `RecommendationService`, `DynamicRuleService`, `RuleStatisticService`, `RecommendationBotService` | Бизнес-логика |
| Правила | `RecommendationRuleSet` и три реализации | Статические правила из первого Т |
| Вычисление правил | `DynamicRuleEvaluator` | Проверка динамических правил |
| Доступ к данным | `RecommendationRepository`, `UserLookupRepository`, `DynamicRuleRepository`, `RuleStatisticRepository` | Работа с двумя базами |
| Инфраструктура | `DataSourceConfig`, `TelegramBotConfiguration`, `ApiExceptionHandler`, `ServiceInfoProvider` | Две базы, бот, ошибки, метаданные |

## 4. Как добавить новое статическое правило

1. Создать класс в пакете `rule`, реализующий `RecommendationRuleSet`.
2. Пометить его `@Component`.
3. В методе `check` вернуть `Optional.of(dto)`, если правило выполнено, иначе `Optional.empty()`.
4. Сервис подхватит бин автоматически, править `RecommendationService` не нужно.

## 5. Как добавить новый тип запроса динамического правила

1. Добавить значение в `QueryType`.
2. Описать проверку аргументов в `DynamicRuleValidator`.
3. Добавить ветку в `DynamicRuleEvaluator.evaluate`.
4. Добавить тест в `DynamicRuleEvaluatorTest`.
