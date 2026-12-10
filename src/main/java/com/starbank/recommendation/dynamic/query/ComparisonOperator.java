
package com.starbank.recommendation.dynamic.query;

import com.starbank.recommendation.dynamic.exception.RuleValidationException;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Операции сравнения, которые поддерживаются в аргументах динамического правила.
 */
public enum ComparisonOperator {

    GREATER(">"),
    LESS("<"),
    EQUAL("="),
    GREATER_OR_EQUAL(">="),
    LESS_OR_EQUAL("<=");

    private final String symbol;

    ComparisonOperator(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Сравнивает два значения выбранным оператором.
     *
     * @param left Левая часть
     * @param right Правая часть
     * @return Результат сравнения
     */
    public boolean test(BigDecimal left, BigDecimal right) {
        int result = left.compareTo(right);
        return switch (this) {
            case GREATER -> result > 0;
            case LESS -> result < 0;
            case EQUAL -> result == 0;
            case GREATER_OR_EQUAL -> result >= 0;
            case LESS_OR_EQUAL -> result <= 0;
        };
    }

    /**
     * Находит оператор по символьному обозначению.
     *
     * @param symbol Символ оператора
     * @return Оператор сравнения
     */
    public static ComparisonOperator fromSymbol(String symbol) {
        return Arrays.stream(values())
                .filter(operator -> operator.symbol.equals(symbol))
                .findFirst()
                .orElseThrow(() -> new RuleValidationException(
                        "Неизвестная операция сравнения: " + symbol));
    }
}
