# Диаграмма поведения

Алгоритм получения рекомендаций:

```mermaid
flowchart TD
    Start([GET /recommendation/user_id]) --> Parse{user_id является UUID?}
    Parse -->|нет| Bad[400 Bad Request]
    Parse -->|да| Fixed[Проверить фиксированные правила]
    Fixed --> Load[Загрузить динамические правила из второй базы]
    Load --> Each{Есть ещё правило?}
    Each -->|нет| Build[Собрать ответ]
    Each -->|да| Query{Есть ещё запрос в правиле?}
    Query -->|нет| Match[Правило выполнено, добавить продукт]
    Query -->|да| Eval[Выполнить запрос]
    Eval --> Negate{negate равен true?}
    Negate -->|да| Invert[Инвертировать результат]
    Negate -->|нет| Check{Результат true?}
    Invert --> Check
    Check -->|нет| Next[Правило не выполнено]
    Check -->|да| Query
    Next --> Each
    Match --> Each
    Build --> End([200 OK, recommendations])
```

Проверка одного запроса динамического правила:

```mermaid
flowchart LR
    Q[query + arguments] --> Type{Тип запроса}
    Type -->|USER_OF| U[COUNT Транзакций по продукту типа X больше 0]
    Type -->|ACTIVE_USER_OF| A[COUNT Транзакций по продукту типа X не меньше 5]
    Type -->|TRANSACTION_SUM_COMPARE| S[SUM По типу продукта X и типу операции Y]
    Type -->|TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW| D[SUM DEPOSIT И SUM WITHDRAW По типу X]
    S --> Cmp[Сравнить с константой C]
    D --> Cmp2[Сравнить две суммы]
    U --> N[Применить negate]
    A --> N
    Cmp --> N
    Cmp2 --> N
```

Алгоритм создания динамического правила:

```mermaid
flowchart TD
    Start([POST /rule]) --> Validate{Тело корректно?}
    Validate -->|нет| Bad[400 Bad Request]
    Validate -->|да| Entity[Собрать DynamicRule с запросами]
    Entity --> Save[Сохранить во вторую базу]
    Save --> Ok([200 OK, Правило с id])
```
