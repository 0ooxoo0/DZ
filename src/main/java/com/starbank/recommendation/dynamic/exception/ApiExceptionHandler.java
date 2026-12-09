
package com.starbank.recommendation.dynamic.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Превращает ошибки работы с правилами в понятные ответы API.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RuleNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(RuleNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(RuleValidationException.class)
    /**
     * Обрабатывает ошибку валидации правила.
     *
     * @param e Исключение валидации
     * @return Ответ с кодом 400 и текстом ошибки
     */
    public ResponseEntity<Map<String, String>> handleValidation(RuleValidationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", e.getMessage()));
    }
}
