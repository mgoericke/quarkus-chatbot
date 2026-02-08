package de.javamark.chatbot.control;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.SessionScoped;

@SessionScoped
@RegisterAiService
public interface ChatBotAiService {

    @SystemMessage("You are a helpful AI assistant. Answer questions clearly and concisely. Always respond in the same language the user is writing in.")
    @InputGuardrails(PromptInjectionGuard.class)
    @OutputGuardrails(ResponseSafetyGuard.class)
    Multi<String> chat(@UserMessage String userMessage);
}
