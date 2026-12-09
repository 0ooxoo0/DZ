
package com.starbank.recommendation.bot;

import com.starbank.recommendation.bot.UserLookupRepository.BankUser;
import com.starbank.recommendation.dto.RecommendationDto;
import com.starbank.recommendation.service.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Проверка текстов телеграм-бота без обращения к Telegram.
 */
class RecommendationBotServiceTest {

    private static final UUID USER_ID = UUID.fromString("cd515076-5d8a-44be-930e-8d4fcb79f42d");

    private UserLookupRepository userLookupRepository;
    private RecommendationService recommendationService;
    private RecommendationBotService botService;

    @BeforeEach
    void setUp() {
        userLookupRepository = mock(UserLookupRepository.class);
        recommendationService = mock(RecommendationService.class);
        botService = new RecommendationBotService(userLookupRepository, recommendationService);
    }

    @Test
    void greetingContainsHelp() {
        String answer = botService.greeting();

        assertThat(answer)
                .contains("Здравствуйте")
                .contains("/recommend");
    }

    @Test
    void returnsRecommendationsForSingleUser() {
        when(userLookupRepository.findByFullName("Иван", "Иванов"))
                .thenReturn(List.of(new BankUser(USER_ID, "Иван", "Иванов")));
        when(recommendationService.getRecommendations(USER_ID)).thenReturn(List.of(
                new RecommendationDto("Invest 500", UUID.randomUUID(), "text"),
                new RecommendationDto("Top Saving", UUID.randomUUID(), "text")));

        String answer = botService.recommend("/recommend Иван Иванов");

        assertThat(answer)
                .contains("Здравствуйте Иван Иванов")
                .contains("Новые продукты для вас:")
                .contains("- Invest 500")
                .contains("- Top Saving");
    }

    @Test
    void returnsNotFoundWhenUserIsMissing() {
        when(userLookupRepository.findByFullName("Нет", "Такого")).thenReturn(List.of());

        assertThat(botService.recommend("/recommend Нет Такого"))
                .isEqualTo("Пользователь не найден");
    }

    @Test
    void returnsNotFoundWhenSeveralUsersFound() {
        when(userLookupRepository.findByFullName("Иван", "Иванов")).thenReturn(List.of(
                new BankUser(USER_ID, "Иван", "Иванов"),
                new BankUser(UUID.randomUUID(), "Иван", "Иванов")));

        assertThat(botService.recommend("/recommend Иван Иванов"))
                .isEqualTo("Пользователь не найден");
    }

    @Test
    void returnsHelpForUnknownCommand() {
        assertThat(botService.recommend("/unknown"))
                .contains("/recommend");
    }
}
