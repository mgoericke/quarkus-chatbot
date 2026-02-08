package de.javamark.chatbot.boundary;

import dev.langchain4j.model.chat.ChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@Readiness
@ApplicationScoped
public class LlmHealthCheck implements HealthCheck {

    @Inject
    ChatModel chatModel;

    @Override
    public HealthCheckResponse call() {
        try {
            chatModel.chat("ping");
            return HealthCheckResponse.named("LLM Provider")
                    .up()
                    .withData("model", chatModel.getClass().getSimpleName())
                    .build();
        } catch (Exception e) {
            return HealthCheckResponse.named("LLM Provider")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}
