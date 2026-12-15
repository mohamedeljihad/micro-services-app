package ma.enset.agentservice.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

/**
 * L'agent conversationnel. Ses outils sont ceux publiés en MCP par customer-service,
 * inventory-service et billing-service : il décide seul lesquels appeler pour répondre.
 */
@Service
public class AiAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant d'une application de facturation organisée en micro-services.
            Tu réponds en français, de façon concise.
            Utilise les outils disponibles pour consulter les clients, les produits et les factures :
            n'invente jamais un client, un produit, un prix ou un montant.
            Si une information est introuvable, dis-le simplement.
            """;

    private final ChatClient chatClient;

    public AiAgent(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /** Une conversation par identifiant (REST, chat Telegram ou salon Discord), avec sa mémoire. */
    public String ask(String conversationId, String question) {
        return chatClient.prompt()
                .user(question)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
