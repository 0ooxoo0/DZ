# Таблица трейсинга требований

Связь требований из [01-requirements.md](01-requirements.md) с реализацией и проверкой.

| Требование | Реализация | Проверка |
|---|---|---|
| US-01 | `RecommendationController`, `RecommendationService` | `RecommendationControllerIntegrationTest` |
| US-02 | `rule/*RuleSet` | `RecommendationRuleSetTest` |
| US-03 | `dynamic/controller/RuleController`, `DynamicRuleService` | `DynamicRuleControllerIntegrationTest` |
| FR-01 | `RecommendationController.getRecommendations` | `RecommendationControllerIntegrationTest` |
| FR-02 | `RecommendationService.getRecommendations` | `RecommendationControllerIntegrationTest.returnsEmptyRecommendationsWhenNothingMatched` |
| FR-03 | `RecommendationController.parseUserId` | `RecommendationControllerIntegrationTest.rejectsMalformedUserId` |
| FR-04 | `Invest500RuleSet` | `RecommendationRuleSetTest.invest500` |
| FR-05 | `TopSavingRuleSet` | `RecommendationRuleSetTest.topSaving` |
| FR-06 | `SimpleCreditRuleSet` | `RecommendationRuleSetTest.simpleCredit` |
| FR-07 | `RuleController.create`, `DynamicRuleService.create` | `DynamicRuleControllerIntegrationTest.createsRuleAndReturnsItWithGeneratedId` |
| FR-08 | `RuleController.findAll` | `DynamicRuleControllerIntegrationTest.listsAllRulesInDataField` |
| FR-09 | `RuleController.delete`, `DynamicRuleService.delete` | `DynamicRuleControllerIntegrationTest.deletesRuleAndReturnsNoContent`, `deletesRuleByProductId` |
| FR-10 | `RecommendationService` + `DynamicRuleEvaluator` | `DynamicRuleControllerIntegrationTest.recommendsProductWhenDynamicRuleMatches`, `RecommendationServiceTest.addsProductsOfMatchedDynamicRules` |
| FR-11 | `DynamicRuleEvaluator.evaluate` | `DynamicRuleEvaluatorTest` |
| FR-12 | `DynamicRuleEvaluator.evaluateSumCompare` | `DynamicRuleEvaluatorTest.sumCompareUsesOperatorAndConstant` |
| FR-13 | `DynamicRuleEvaluator.evaluateDepositWithdrawCompare` | `DynamicRuleEvaluatorTest.depositWithdrawCompareComparesTwoSums` |
| FR-14 | `DynamicRuleEvaluator.matches` | `DynamicRuleEvaluatorTest.userOfQueryChecksProductPresenceAndAppliesNegate` |
| NFR-02 | `application.properties`, `defaultDataSource` | `@Primary`, `read-only=true` |
| NFR-03 | `RecommendationRepository` | `RecommendationRepositoryTest` |
| NFR-04 | `DynamicRule`, `DynamicRuleQuery`, `DynamicRuleRepository` | `DynamicRuleControllerIntegrationTest` |
| NFR-05 | `db/changelog/db.changelog-master.xml` | запуск Liquibase в тестах |
| NFR-06 | кеши Caffeine | `RecommendationRepositoryCacheTest` |
| NFR-07 | `RecommendationRuleSet` + `@Component` | `RecommendationServiceTest` |
| NFR-08 | `ApiExceptionHandler` | `DynamicRuleControllerIntegrationTest.rejectsRuleWithUnknownQuery` |
| NFR-09 | `pom.xml` | `mvn clean verify` |
