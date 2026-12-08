
package com.starbank.recommendation.dynamic.exception;

/**
 * Ошибка в теле запроса при создании динамического правила.
 */
public class RuleValidationException extends RuntimeException {

    public RuleValidationException(String message) {
        super(message);
    }
}
