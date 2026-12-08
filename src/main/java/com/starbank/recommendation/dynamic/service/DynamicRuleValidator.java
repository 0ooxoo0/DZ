
package com.starbank.recommendation.dynamic.service;

import com.starbank.recommendation.domain.ProductType;
import com.starbank.recommendation.domain.TransactionType;
import com.starbank.recommendation.dynamic.dto.DynamicRuleQueryDto;
import com.starbank.recommendation.dynamic.dto.DynamicRuleRequest;
import com.starbank.recommendation.dynamic.exception.RuleValidationException;
import com.starbank.recommendation.dynamic.query.ComparisonOperator;
import com.starbank.recommendation.dynamic.query.QueryType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Проверяет входящее правило до сохранения в базу.
 */
@Component
public class DynamicRuleValidator {

    public void validate(DynamicRuleRequest request) {
        if (request == null) {
            throw new RuleValidationException("Тело запроса не может быть пустым");
        }
        if (isBlank(request.productName())) {
            throw new RuleValidationException("Не заполнено поле product_name");
        }
        if (request.productId() == null) {
            throw new RuleValidationException("Не заполнено поле product_id");
        }
        if (isBlank(request.productText())) {
            throw new RuleValidationException("Не заполнено поле product_text");
        }
        if (request.rule() == null || request.rule().isEmpty()) {
            throw new RuleValidationException("Правило должно содержать хотя бы один запрос");
        }
        request.rule().forEach(this::validateQuery);
    }

    private void validateQuery(DynamicRuleQueryDto query) {
        if (query == null || query.query() == null) {
            throw new RuleValidationException("Не указан тип запроса query");
        }
        QueryType queryType;
        try {
            queryType = QueryType.valueOf(query.query());
        } catch (IllegalArgumentException e) {
            throw new RuleValidationException("Неизвестный тип запроса: " + query.query());
        }

        List<String> arguments = query.arguments();
        if (arguments == null) {
            throw new RuleValidationException("Не переданы аргументы запроса " + queryType);
        }

        switch (queryType) {
            case USER_OF, ACTIVE_USER_OF -> {
                requireArgumentsCount(arguments, 1, queryType);
                parseProductType(arguments.get(0));
            }
            case TRANSACTION_SUM_COMPARE -> {
                requireArgumentsCount(arguments, 4, queryType);
                parseProductType(arguments.get(0));
                parseTransactionType(arguments.get(1));
                ComparisonOperator.fromSymbol(arguments.get(2));
                validateNonNegativeInt(arguments.get(3));
            }
            case TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW -> {
                requireArgumentsCount(arguments, 2, queryType);
                parseProductType(arguments.get(0));
                ComparisonOperator.fromSymbol(arguments.get(1));
            }
        }
    }

    private void requireArgumentsCount(List<String> arguments, int expected, QueryType queryType) {
        if (arguments.size() != expected) {
            throw new RuleValidationException(
                    "Запрос " + queryType + " должен содержать " + expected + " аргумент(ов)");
        }
    }

    private void parseProductType(String value) {
        try {
            ProductType.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new RuleValidationException("Неизвестный тип продукта: " + value);
        }
    }

    private void parseTransactionType(String value) {
        try {
            TransactionType.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new RuleValidationException("Неизвестный тип транзакции: " + value);
        }
    }

    private void validateNonNegativeInt(String value) {
        try {
            int number = Integer.parseInt(value);
            if (number < 0) {
                throw new RuleValidationException("Константа сравнения не может быть отрицательной");
            }
        } catch (NumberFormatException e) {
            throw new RuleValidationException("Константа сравнения должна быть целым числом: " + value);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
