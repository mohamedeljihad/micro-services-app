package ma.enset.agentservice.web;

import ma.enset.agentservice.agent.AiAgent;
import org.springframework.web.bind.annotation.*;

/** Client REST de l'agent : GET /chat?query=...&conversationId=... (aussi via la gateway). */
@RestController
public class AgentRestController {

    private final AiAgent aiAgent;

    public AgentRestController(AiAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "web") String conversationId) {
        return aiAgent.ask(conversationId, query);
    }
}
