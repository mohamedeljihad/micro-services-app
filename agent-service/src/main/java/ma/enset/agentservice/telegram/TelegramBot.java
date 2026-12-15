package ma.enset.agentservice.telegram;

import ma.enset.agentservice.agent.AiAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/** Étape 10 : client Telegram de l'agent. Actif seulement si TELEGRAM_BOT_TOKEN est défini. */
@Component
@ConditionalOnExpression("!'${telegram.bot.token:}'.isEmpty()")
public class TelegramBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private static final int TELEGRAM_MAX_LENGTH = 4096;

    private final String botToken;
    private final TelegramClient telegramClient;
    private final AiAgent aiAgent;

    public TelegramBot(@Value("${telegram.bot.token}") String botToken, AiAgent aiAgent) {
        this.botToken = botToken;
        this.telegramClient = new OkHttpTelegramClient(botToken);
        this.aiAgent = aiAgent;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        String chatId = update.getMessage().getChatId().toString();
        String question = update.getMessage().getText();
        try {
            telegramClient.execute(SendChatAction.builder().chatId(chatId).action(ActionType.TYPING.toString()).build());
            String answer = aiAgent.ask("telegram-" + chatId, question);
            if (answer.length() > TELEGRAM_MAX_LENGTH) answer = answer.substring(0, TELEGRAM_MAX_LENGTH);
            telegramClient.execute(SendMessage.builder().chatId(chatId).text(answer).build());
        } catch (TelegramApiException e) {
            log.error("Envoi Telegram impossible", e);
        }
    }
}
