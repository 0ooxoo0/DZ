# Архитектура

## 1. Диаграмма компонентов

```mermaid
flowchart LR
    Client["Сотрудник банка<br/>(клиент REST API)"]

    subgraph App["recommendation-service (Spring Boot)"]
        Controller["RecommendationController<br/>&lt;&lt;RestController&gt;&gt;"]
        RuleController["RuleController<br/>&lt;&lt;RestController&gt;&gt;"]
        Service["RecommendationService<br/>&lt;&lt;Service&gt;&gt;"]
        RuleService["DynamicRuleService<br/>&lt;&lt;Service&gt;&gt;"]
        Rules["RecommendationRuleSet<br/>&lt;&lt;interface&gt;&gt;<br/>Invest500RuleSet, TopSavingRuleSet,<br/>SimpleCreditRuleSet"]
        Evaluator["DynamicRuleEvaluator<br/>&lt;&lt;Component&gt;&gt;"]
        Repo["RecommendationRepository<br/>&lt;&lt;Repository&gt;&gt;"]
        RuleRepo["DynamicRuleRepository<br/>&lt;&lt;JpaRepository&gt;&gt;"]
        Jdbc["JdbcTemplate"]
        Jpa["JPA / Hibernate"]
    end

    BankDB[("H2<br/>transaction.mv.db<br/>READ_ONLY")]
    RulesDB[("PostgreSQL<br/>dynamic rules")]

    Client -->|"GET /recommendation/{user_id}"| Controller
    Client -->|"POST /rule, GET /rule, DELETE /rule/{id}"| RuleController
    Controller --> Service
    RuleController --> RuleService
    Service --> Rules
    Service --> Evaluator
    Service --> RuleRepo
    RuleService --> RuleRepo
    Rules --> Repo
    Evaluator --> Repo
    Repo --> Jdbc
    Jdbc --> BankDB
    RuleRepo --> Jpa
    Jpa --> RulesDB
```

| Компонент | Ответственность |
|---|---|
| `RecommendationController` | Приём HTTP-запроса рекомендаций, разбор `user_id`, формирование ответа |
| `RuleController` | REST API динамических правил |
| `RecommendationService` | Опрос фиксированных и динамических правил, сбор уникальных рекомендаций |
| `DynamicRuleService` | Сохранение, удаление и выдача правил, проверка входных данных |
| `RecommendationRuleSet` | Контракт фиксированного набора правил одной рекомендации |
| `DynamicRuleEvaluator` | Проверка запросов динамического правила для пользователя |
| `RecommendationRepository` | SQL к основной базе через `JdbcTemplate` и кеши Caffeine |
| `DynamicRuleRepository` | JPA-репозиторий второй базы |
| `DataSourceConfig` | Две базы, `@Primary` для основной, JPA и Liquibase для второй |

## 2. Диаграмма классов

```mermaid
classDiagram
    class RecommendationController {
        -RecommendationService recommendationService
        +getRecommendations(String userId) RecommendationResponse
    }

    class RecommendationService {
        -ListRecommendationRuleSet ruleSets
        -DynamicRuleRepository dynamicRuleRepository
        -DynamicRuleEvaluator dynamicRuleEvaluator
        +getRecommendations(UUID userId) ListRecommendationDto
    }

    class DynamicRuleEvaluator {
        +matches(DynamicRule rule, UUID userId) boolean
    }

    class DynamicRule {
        -UUID id
        -String productName
        -UUID productId
        -String productText
        -ListDynamicRuleQuery queries
    }

    class DynamicRuleQuery {
        -QueryType queryType
        -boolean negate
        -ListString arguments
    }

    class RecommendationRepository {
        +hasProductOfType(UUID, ProductType) boolean
        +countTransactions(UUID, ProductType) long
        +sumByProductTypeAndTransactionType(UUID, ProductType, TransactionType) BigDecimal
    }

    RecommendationController --> RecommendationService
    RecommendationService --> RecommendationRuleSet
    RecommendationService --> DynamicRuleEvaluator
    RecommendationService --> DynamicRuleRepository
    DynamicRuleEvaluator --> RecommendationRepository
    DynamicRuleRepository --> DynamicRule
    DynamicRule --> "1..*" DynamicRuleQuery
    RecommendationRuleSet <|.. Invest500RuleSet
    RecommendationRuleSet <|.. TopSavingRuleSet
    RecommendationRuleSet <|.. SimpleCreditRuleSet
```

## 3. Схема данных второй базы

```mermaid
erDiagram
    DYNAMIC_RULE ||--o{ DYNAMIC_RULE_QUERY : "Содержит"
    DYNAMIC_RULE_QUERY ||--o{ DYNAMIC_RULE_QUERY_ARGUMENT : "Аргументы"

    DYNAMIC_RULE {
        UUID id PK
        VARCHAR product_name
        UUID product_id
        TEXT product_text
    }
    DYNAMIC_RULE_QUERY {
        UUID id PK
        UUID rule_id FK
        VARCHAR query_type
        BOOLEAN negate
        INT query_order
    }
    DYNAMIC_RULE_QUERY_ARGUMENT {
        UUID query_id FK
        INT argument_order
        VARCHAR argument_value
    }
```

Схема создаётся Liquibase при старте приложения. Основная база банка не меняется.

## 4. Обработка запроса рекомендаций

1. `RecommendationService` проверяет три фиксированных набора правил.
2. Загружает все динамические правила из второй базы.
3. Для каждого правила `DynamicRuleEvaluator` выполняет все запросы; результаты объединяются через «».
4. Продукты подошедших правил добавляются в ответ; дубли по `product_id` устраняются.
