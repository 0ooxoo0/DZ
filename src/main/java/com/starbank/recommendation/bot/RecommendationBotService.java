
package com.starbank.recommendation.bot;

import com.starbank.recommendation.bot.UserLookupRepository.BankUser;
import com.starbank.recommendation.dto.RecommendationDto;
import com.starbank.recommendation.service.RecommendationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Логика телеграм-бота: разбор команды и текст ответа.
 * <p>
 * Вынесена отдельно от самого бота, чтобы её можно было проверить тестами
 * без обращения к Telegram.
 */
@Service
public class RecommendationBotService {

    static final String USER_NOT_FOUND = "Пользователь не найден";

    static final String HELP = """
            Здравствуйте! Я помогу подобрать банковские продукты.
            Доступная команда:
            /recommend Имя Фамилия — Показать рекомендации для клиента
            """;

    private final UserLookupRepository userLookupRepository;
    private final RecommendationService recommendationService;

    /**
     * Создаёт сервис бота.
     *
     * @param userLookupRepository Поиск пользователя
     * @param recommendationService Сервис рекомендаций
     */
    public RecommendationBotService(UserLookupRepository userLookupRepository,
                                    RecommendationService recommendationService) {
        this.userLookupRepository = userLookupRepository;
        this.recommendationService = recommendationService;
    }

    /** Приветствие и справка при первом обращении к боту. */
    public String greeting() {
        return HELP;
    }

    /**
     * Обрабатывает команду /recommend. Если пользователь не найден или найдено
     * несколько пользователей, возвращается «Пользователь не найден».
     */
    public String recommend(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length < 3 || !"/recommend".equalsIgnoreCase(parts[0])) {
            return "Не понял команду.\n\n" + HELP;
        }

        String firstName = parts[1];
        String lastName = parts[2];
        List<BankUser> users = userLookupRepository.findByFullName(firstName, lastName);
        if (users.size() != 1) {
            return USER_NOT_FOUND;
        }

        BankUser user = users.get(0);
        List<RecommendationDto> recommendations = recommendationService.getRecommendations(user.id());
        return formatAnswer(user, recommendations);
    }

    private String formatAnswer(BankUser user, List<RecommendationDto> recommendations) {
        StringBuilder answer = new StringBuilder();
        answer.append("Здравствуйте ").append(user.fullName()).append("!\n\n");
        answer.append("Новые продукты для вас:\n");
        if (recommendations.isEmpty()) {
            answer.append("Пока нет новых предложений.");
            return answer.toString();
        }
        for (RecommendationDto recommendation : recommendations) {
            answer.append("- ").append(recommendation.name()).append("\n");
        }
        return answer.toString().stripTrailing();
    }

}
