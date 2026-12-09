
package com.starbank.recommendation.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Телеграм-бот, который выдаёт рекомендации по имени пользователя.
 * <p>
 * Бот включается только при telegram.bot.enabled=true: без этого приложение
 * работает как обычный REST-сервис. При первом обращении бот присылает
 * приветствие со справкой, дальше понимает команду /recommend.
 * <p>
 * Если задан прокси (telegram.bot.proxy.*), запросы к Telegram идут через него:
 * в ряде сетей прямой доступ к API заблокирован.
 */
@Component
@ConditionalOnProperty(prefix = "telegram.bot", name = "enabled", havingValue = "true")
public class RecommendationTelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(RecommendationTelegramBot.class);

    private final RecommendationBotService botService;
    private final String botUsername;
    private final String botToken;

    /**
     * Создаёт бота с настройками прокси.
     *
     * @param botService Логика бота
     * @param botUsername Имя бота в Telegram
     * @param botToken Токен от BotFather
     * @param proxyType Тип прокси
     * @param proxyHost Хост прокси
     * @param proxyPort Порт прокси
     */
    public RecommendationTelegramBot(RecommendationBotService botService,
                                     @Value("${telegram.bot.username}") String botUsername,
                                     @Value("${telegram.bot.token}") String botToken,
                                     @Value("${telegram.bot.proxy.type:}") String proxyType,
                                     @Value("${telegram.bot.proxy.host:}") String proxyHost,
                                     @Value("${telegram.bot.proxy.port:0}") int proxyPort) {
        super(buildOptions(proxyType, proxyHost, proxyPort));
        this.botService = botService;
        this.botUsername = botUsername;
        this.botToken = botToken;
    }

    private static DefaultBotOptions buildOptions(String proxyType, String proxyHost, int proxyPort) {
        DefaultBotOptions options = new DefaultBotOptions();
        if (proxyHost == null || proxyHost.isBlank() || proxyPort <= 0) {
            options.setProxyType(DefaultBotOptions.ProxyType.NO_PROXY);
            return options;
        }
        options.setProxyType(parseProxyType(proxyType));
        options.setProxyHost(proxyHost);
        options.setProxyPort(proxyPort);
        return options;
    }

    private static DefaultBotOptions.ProxyType parseProxyType(String proxyType) {
        if (proxyType == null || proxyType.isBlank()) {
            return DefaultBotOptions.ProxyType.HTTP;
        }
        try {
            return DefaultBotOptions.ProxyType.valueOf(proxyType.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Неизвестный тип прокси {}, используется HTTP", proxyType);
            return DefaultBotOptions.ProxyType.HTTP;
        }
    }

    @Override
    /** {@inheritDoc} */
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    /** {@inheritDoc} */
    public String getBotToken() {
        return botToken;
    }

    @Override
    /** {@inheritDoc} */
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        if (!message.hasText()) {
            return;
        }
        String text = message.getText().trim();
        String answer;
        if ("/start".equalsIgnoreCase(text) || "/help".equalsIgnoreCase(text)) {
            answer = botService.greeting();
        } else {
            answer = botService.recommend(text);
        }
        send(message.getChatId(), answer);
    }

    private void send(Long chatId, String text) {
        SendMessage message = new SendMessage(chatId.toString(), text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить сообщение в телеграм", e);
        }
    }
}
