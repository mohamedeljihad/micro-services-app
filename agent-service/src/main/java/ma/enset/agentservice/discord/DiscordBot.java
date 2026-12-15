package ma.enset.agentservice.discord;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import ma.enset.agentservice.agent.AiAgent;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/**
 * Étape 10 : client Discord de l'agent (JDA). Actif seulement si DISCORD_BOT_TOKEN est défini.
 * Dans le portail développeur Discord, activer l'intent « Message Content ».
 */
@Component
@ConditionalOnExpression("!'${discord.bot.token:}'.isEmpty()")
public class DiscordBot extends ListenerAdapter {

    private static final int DISCORD_MAX_LENGTH = 2000;

    private final String botToken;
    private final AiAgent aiAgent;
    private JDA jda;

    public DiscordBot(@Value("${discord.bot.token}") String botToken, AiAgent aiAgent) {
        this.botToken = botToken;
        this.aiAgent = aiAgent;
    }

    @PostConstruct
    public void start() {
        jda = JDABuilder.createDefault(botToken)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(this)
                .build();
    }

    @PreDestroy
    public void stop() {
        if (jda != null) jda.shutdown();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        String question = event.getMessage().getContentDisplay();
        if (question.isBlank()) return;
        event.getChannel().sendTyping().queue();
        String answer = aiAgent.ask("discord-" + event.getChannel().getId(), question);
        if (answer.length() > DISCORD_MAX_LENGTH) answer = answer.substring(0, DISCORD_MAX_LENGTH);
        event.getMessage().reply(answer).queue();
    }
}
