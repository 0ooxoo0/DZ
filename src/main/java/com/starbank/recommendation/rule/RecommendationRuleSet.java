package com.starbank.recommendation.rule;

import com.starbank.recommendation.dto.RecommendationDto;

import java.util.Optional;
import java.util.UUID;

/**
 * Контракт статического правила рекомендации.
 * <p>
 * Каждая реализация — отдельный бин {@code @Component}. Сервис собирает все бины
 * автоматически, поэтому новое правило добавляется без правки {@code RecommendationService}.
 */
public interface RecommendationRuleSet {

    /**
     * Проверяет правило для пользователя.
     *
     * @param userId Идентификатор пользователя
     * @return Рекомендация, если правило выполнено, иначе {@link Optional#empty()}
     */
    Optional<RecommendationDto> check(UUID userId);
}
