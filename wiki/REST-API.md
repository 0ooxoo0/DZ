# REST API

Спецификация OpenAPI 3.0.3. Файл в репозитории: [docs/05-api.yaml](../blob/main/docs/05-api.yaml).

```yaml
openapi: 3.0.3
info:
  title: Recommendation Service API — банк «Стар»
  description: |
    Сервис рекомендаций банковских продуктов. По идентификатору клиента возвращает список
    продуктов, правила которых клиент удовлетворяет.

    Правила бывают двух видов:
      * фиксированные — заданы в коде (Invest 500, Top Saving, Простой кредит);
      * динамические — хранятся во второй базе и добавляются через API /rule.

    Динамическое правило — массив запросов. Каждый запрос проверяется отдельно и возвращает
    true или false. Правило выполнено, когда все запросы вернули true. Модификатор negate
    инвертирует результат запроса.

    Поддерживаемые запросы:
      * USER_OF — у пользователя есть хотя бы одна транзакция по продукту типа X;
      * ACTIVE_USER_OF — у пользователя не меньше пяти транзакций по продукту типа X;
      * TRANSACTION_SUM_COMPARE — сумма транзакций типа Y по продуктам типа X
        сравнивается с константой C;
      * TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW — сумма пополнений по продуктам типа X
        сравнивается с суммой трат по продуктам того же типа.
  version: 0.2.0
  contact:
    name: Dmitriy
    email: d.sherin@list.ru
servers:
  - url: http://localhost:8080
    description: Локальный запуск
paths:
  /recommendation/{user_id}:
    get:
      summary: Получить рекомендации для клиента
      operationId: getRecommendations
      tags:
        - recommendation
      parameters:
        - name: user_id
          in: path
          required: true
          description: Идентификатор пользователя в формате UUID
          schema:
            type: string
            format: uuid
          example: cd515076-5d8a-44be-930e-8d4fcb79f42d
      responses:
        '200':
          description: Список рекомендаций; пустой массив, если ни одно правило не выполнено
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/RecommendationResponse'
              examples:
                withRecommendations:
                  summary: Клиент подходит под правило
                  value:
                    user_id: cd515076-5d8a-44be-930e-8d4fcb79f42d
                    recommendations:
                      - name: Invest 500
                        id: 147f6a0f-3b91-413b-ab99-87f081d60d5a
                        text: Откройте свой путь к успеху
                empty:
                  summary: Рекомендаций нет
                  value:
                    user_id: 00000000-0000-0000-0000-000000000004
                    recommendations: []
        '400':
          description: user_id не является корректным UUID
  /rule:
    post:
      summary: Создать динамическое правило рекомендации
      operationId: createRule
      tags:
        - rule
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/DynamicRuleRequest'
            example:
              product_name: Простой кредит
              product_id: ab138afb-f3ba-4a93-b74f-0fcee86d447f
              product_text: Текст рекомендации
              rule:
                - query: USER_OF
                  arguments:
                    - CREDIT
                  negate: true
                - query: TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW
                  arguments:
                    - DEBIT
                    - '>'
                  negate: false
                - query: TRANSACTION_SUM_COMPARE
                  arguments:
                    - DEBIT
                    - DEPOSIT
                    - '>'
                    - '100000'
                  negate: false
      responses:
        '200':
          description: Правило сохранено, в ответе то же правило с присвоенным id
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/DynamicRule'
        '400':
          description: Некорректное тело запроса
    get:
      summary: Получить список всех динамических правил
      operationId: getAllRules
      tags:
        - rule
      responses:
        '200':
          description: Все правила в поле data
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/DynamicRuleList'
  /rule/{id}:
    delete:
      summary: Удалить динамическое правило
      operationId: deleteRule
      tags:
        - rule
      parameters:
        - name: id
          in: path
          required: true
          description: Идентификатор правила; если правила с таким id нет, ищется правило с таким product_id
          schema:
            type: string
            format: uuid
      responses:
        '204':
          description: Правило удалено
        '404':
          description: Правило не найдено
  /rule/stats:
    get:
      summary: Статистика срабатываний всех динамических правил
      operationId: getRuleStats
      tags:
        - rule
      responses:
        '200':
          description: Все правила со счётчиками; правила без срабатываний имеют count = 0
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/RuleStats'
  /management/clear-caches:
    post:
      summary: Очистить кеши рекомендаций
      operationId: clearCaches
      tags:
        - management
      responses:
        '200':
          description: Кеши очищены, следующие запросы пойдут в базу
  /management/info:
    get:
      summary: Информация о сервисе
      operationId: getServiceInfo
      tags:
        - management
      responses:
        '200':
          description: Имя и версия сервиса из pom.xml
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ServiceInfo'
components:
  schemas:
    RuleStats:
      type: object
      required:
        - stats
      properties:
        stats:
          type: array
          items:
            $ref: '#/components/schemas/RuleStatistic'
    RuleStatistic:
      type: object
      required:
        - rule_id
        - count
      properties:
        rule_id:
          type: string
          format: uuid
          description: Идентификатор правила
        count:
          type: string
          description: Число срабатываний правила
          example: '3'
    ServiceInfo:
      type: object
      required:
        - name
        - version
      properties:
        name:
          type: string
          description: ArtifactId сервиса из pom.xml
          example: recommendation-service
        version:
          type: string
          description: Version сервиса из pom.xml
          example: 0.1.0-SNAPSHOT

    RecommendationResponse:
      type: object
      required:
        - user_id
        - recommendations
      properties:
        user_id:
          type: string
          format: uuid
          description: Идентификатор пользователя из запроса
        recommendations:
          type: array
          description: Рекомендованные продукты; пустой массив, если рекомендаций нет
          items:
            $ref: '#/components/schemas/RecommendationDto'
    RecommendationDto:
      type: object
      required:
        - name
        - id
        - text
      properties:
        name:
          type: string
          description: Имя продукта
          example: Invest 500
        id:
          type: string
          format: uuid
          description: Идентификатор продукта
          example: 147f6a0f-3b91-413b-ab99-87f081d60d5a
        text:
          type: string
          description: Текст рекомендации
    DynamicRuleRequest:
      type: object
      required:
        - product_name
        - product_id
        - product_text
        - rule
      properties:
        product_name:
          type: string
          description: Имя рекомендуемого продукта
        product_id:
          type: string
          format: uuid
          description: Идентификатор рекомендуемого продукта
        product_text:
          type: string
          description: Текст рекомендации
        rule:
          type: array
          description: Запросы правила; правило выполнено, когда все запросы вернули true
          items:
            $ref: '#/components/schemas/DynamicRuleQuery'
    DynamicRule:
      allOf:
        - $ref: '#/components/schemas/DynamicRuleRequest'
        - type: object
          required:
            - id
          properties:
            id:
              type: string
              format: uuid
              description: Идентификатор правила, присвоенный при сохранении
    DynamicRuleList:
      type: object
      required:
        - data
      properties:
        data:
          type: array
          items:
            $ref: '#/components/schemas/DynamicRule'
    DynamicRuleQuery:
      type: object
      required:
        - query
        - arguments
        - negate
      properties:
        query:
          type: string
          description: Тип запроса
          enum:
            - USER_OF
            - ACTIVE_USER_OF
            - TRANSACTION_SUM_COMPARE
            - TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW
        arguments:
          type: array
          description: |
            Аргументы запроса:
              * USER_OF, ACTIVE_USER_OF — тип продукта;
              * TRANSACTION_SUM_COMPARE — тип продукта, тип транзакции, операция сравнения, константа;
              * TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW — тип продукта, операция сравнения.
          items:
            type: string
        negate:
          type: boolean
          description: Инвертировать результат запроса
```
