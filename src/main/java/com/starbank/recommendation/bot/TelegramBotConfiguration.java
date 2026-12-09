
package com.starbank.recommendation.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * Регистрирует бота в Telegram после старта приложения.
 * <p>
 * Включается только при telegram.bot.enabled=true. Если Telegram недоступен
 * (нет сети, неверный токен), приложение продолжает работать: в лог пишется
 * предупреждение, а REST API остаётся доступным.
 */
@Component
@ConditionalOnProperty(prefix = "telegram.bot", name = "enabled", havingValue = "true")
public class TelegramBotConfiguration {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfiguration.class);

    private final RecommendationTelegramBot bot;

    /**
     * Создаёт конфигурацию бота.
     *
     * @param bot Бот
     */
    public TelegramBotConfiguration(RecommendationTelegramBot bot) {
        this.bot = bot;
    }

    @EventListener(ApplicationReadyEvent.class)
    /**
     * Регистрирует бота в Telegram после старта приложения.
     */
    public void registerBot() {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(bot);
            log.info("Телеграм-бот @{} запущен", bot.getBotUsername());
        } catch (TelegramApiException | RuntimeException e) {
            log.warn("Не удалось зарегистрировать телеграм-бота: {}", e.getMessage());
        }
    }
}
