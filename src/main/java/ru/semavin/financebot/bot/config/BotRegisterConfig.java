package ru.semavin.financebot.bot.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.updates.DeleteWebhook;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Configuration
@RequiredArgsConstructor
public class BotRegisterConfig {

    private static final Logger log = LoggerFactory.getLogger(BotRegisterConfig.class);

    @Value("${BOT_TOKEN_FIN}")
    private String botToken;


    @Bean
    public OkHttpTelegramClient okHttpTelegramClient() {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    public TelegramBotsLongPollingApplication telegramBotsLongPollingApplication() {
        return new TelegramBotsLongPollingApplication();
    }

    @Bean
    public CommandLineRunner registerBotRunner(TelegramBotsLongPollingApplication longPollingApp,
                                               LongPollingSingleThreadUpdateConsumer updateConsumer) {
        log.info("Registering bot");
        return args -> {
            try {
                deleteWebHook();
                var session = longPollingApp.registerBot(botToken, updateConsumer);
                log.info("Bot registered {}",
                        session.isRunning());
            } catch (TelegramApiException e) {
                log.error("Error registering bot {}", e.getMessage());
            }
        };

    }

    private void deleteWebHook() throws TelegramApiException {
        log.info("Deleting webhook");
        var client = new OkHttpTelegramClient(botToken);
        client.execute(new DeleteWebhook());
        log.info("Deleting webhook success");
    }
}
