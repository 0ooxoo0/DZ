
package com.starbank.recommendation.dynamic.exception;

import java.util.UUID;

/**
 * Правило с указанным идентификатором не найдено.
 */
public class RuleNotFoundException extends RuntimeException {

    public RuleNotFoundException(UUID id) {
        super("Правило с id " + id + " не найдено");
    }
}
