package de.javamark.chatbot.boundary;

import de.javamark.chatbot.control.ChatBotAiService;
import de.javamark.chatbot.entity.ChatMessage;
import dev.langchain4j.guardrail.InputGuardrailException;
import dev.langchain4j.guardrail.OutputGuardrailException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import io.smallrye.mutiny.Multi;
import io.vertx.core.json.JsonObject;
import org.jboss.logging.Logger;

import java.util.concurrent.atomic.AtomicBoolean;

@WebSocket(path = "/chat")
public class ChatWebSocket {

    private static final Logger LOG = Logger.getLogger(ChatWebSocket.class);

    private final ChatBotAiService aiService;
    private final Counter chatRequestCounter;
    private final Timer llmResponseTimer;
    private final AtomicBoolean streaming = new AtomicBoolean(false);

    ChatWebSocket(ChatBotAiService aiService, MeterRegistry registry) {
        this.aiService = aiService;
        this.chatRequestCounter = Counter.builder("chatbot.requests.total")
                .description("Total chat requests received")
                .register(registry);
        this.llmResponseTimer = Timer.builder("chatbot.llm.response.duration")
                .description("LLM response duration")
                .register(registry);
    }

    @OnOpen
    void onOpen(WebSocketConnection connection) {
        LOG.debugf("WebSocket session opened: %s", connection.id());
    }

    @OnTextMessage
    public Multi<String> onMessage(String message, WebSocketConnection connection) {
        LOG.debugf("Received message from session %s: %s", connection.id(), message);

        JsonObject input;
        try {
            input = new JsonObject(message);
        } catch (Exception e) {
            LOG.warnf("Invalid JSON from session %s: %s", connection.id(), message);
            return Multi.createFrom().item(errorFrame("Invalid message format."));
        }

        String type = input.getString("type");
        if (!"user_message".equals(type)) {
            return Multi.createFrom().item(errorFrame("Unknown message type."));
        }

        String content = input.getString("content");

        // T012: Input validation
        if (content == null || content.isBlank()) {
            return Multi.createFrom().item(errorFrame("Message content must not be empty."));
        }
        if (content.length() > ChatMessage.MAX_USER_CONTENT_LENGTH) {
            return Multi.createFrom().item(
                    errorFrame("Message must not exceed " + ChatMessage.MAX_USER_CONTENT_LENGTH + " characters."));
        }

        if (!streaming.compareAndSet(false, true)) {
            return Multi.createFrom().item(errorFrame("Please wait for the current response to complete."));
        }

        chatRequestCounter.increment();
        Timer.Sample sample = Timer.start();
        LOG.debugf("Forwarding message to LLM for session %s", connection.id());

        return aiService.chat(content)
                .map(token -> tokenFrame(token))
                .onCompletion().continueWith(doneFrame())
                .onTermination().invoke(() -> {
                    sample.stop(llmResponseTimer);
                    streaming.set(false);
                })
                .onFailure().recoverWithMulti(error -> {
                    LOG.warnf("LLM error for session %s: %s", connection.id(), error.getMessage());
                    sample.stop(llmResponseTimer);
                    streaming.set(false);
                    String errorMsg;
                    if (error instanceof InputGuardrailException) {
                        errorMsg = "Your message was blocked by our safety filter.";
                    } else if (error instanceof OutputGuardrailException) {
                        errorMsg = "The response was blocked by our safety filter.";
                    } else {
                        errorMsg = "An error occurred while processing your request.";
                    }
                    return Multi.createFrom().item(errorFrame(errorMsg));
                });
    }

    @OnClose
    void onClose(WebSocketConnection connection) {
        LOG.debugf("WebSocket session closed: %s", connection.id());
    }

    private static String tokenFrame(String content) {
        return new JsonObject()
                .put("type", "token")
                .put("content", content)
                .encode();
    }

    private static String doneFrame() {
        return new JsonObject()
                .put("type", "done")
                .encode();
    }

    private static String errorFrame(String message) {
        return new JsonObject()
                .put("type", "error")
                .put("content", message)
                .encode();
    }
}
