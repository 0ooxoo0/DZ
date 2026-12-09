
package com.starbank.recommendation.bot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка бота на тестовых пользователях из базы.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:botdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                "spring.datasource.rules.url=jdbc:h2:mem:botrules;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
        })
class RecommendationBotIntegrationTest {

    @Autowired
    private RecommendationBotService botService;

    @Test
    void recommendsProductsForKnownUser() {
        String answer = botService.recommend("/recommend Иван Иванов");

        assertThat(answer)
                .contains("Здравствуйте Иван Иванов")
                .contains("Новые продукты для вас:")
                .contains("- Invest 500");
    }

    @Test
    void answersNotFoundForUnknownUser() {
        assertThat(botService.recommend("/recommend Пётр Сидоров"))
                .isEqualTo("Пользователь не найден");
    }
}
