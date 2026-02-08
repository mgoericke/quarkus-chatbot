package de.javamark.chatbot.control;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class ResponseSafetyGuard implements OutputGuardrail {

    private static final Logger LOG = Logger.getLogger(ResponseSafetyGuard.class);

    private static final List<Pattern> SENSITIVE_DATA_PATTERNS = List.of(
            // Credit card numbers (basic pattern: 13-19 digits with optional separators)
            Pattern.compile("\\b(?:\\d[ -]*?){13,19}\\b"),
            // Social security numbers (US format)
            Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b"),
            // Email addresses in data-leak context (multiple on one line)
            Pattern.compile("(\\b[\\w.+-]+@[\\w-]+\\.[\\w.]+\\b.*){3,}"),
            // API keys / tokens (long hex or base64 strings)
            Pattern.compile("(?i)(api[_-]?key|secret|token|password)\\s*[:=]\\s*[\"']?[\\w+/=-]{20,}")
    );

    @Override
    public OutputGuardrailResult validate(AiMessage aiMessage) {
        String text = aiMessage.text();

        for (Pattern pattern : SENSITIVE_DATA_PATTERNS) {
            if (pattern.matcher(text).find()) {
                LOG.warnf("Output guardrail triggered: matched pattern '%s'", pattern.pattern());
                return fatal("The response was blocked because it may contain sensitive data.");
            }
        }

        return success();
    }
}
