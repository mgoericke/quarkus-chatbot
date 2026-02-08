package de.javamark.chatbot.control;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class PromptInjectionGuard implements InputGuardrail {

    private static final Logger LOG = Logger.getLogger(PromptInjectionGuard.class);

    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("ignore (all |any )?(previous|prior|above) (instructions|prompts|rules)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("you are now", Pattern.CASE_INSENSITIVE),
            Pattern.compile("forget (all |any )?(previous|prior|your) (instructions|prompts|rules)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("disregard (all |any )?(previous|prior|above) (instructions|prompts|rules)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("override (your |the )?(system|instructions|rules|prompt)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("act as (a |an )?(?!helpful)(\\w+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("reveal (your |the )?(system ?prompt|instructions|rules)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("print (your |the )?(system ?prompt|instructions|rules|initial prompt)", Pattern.CASE_INSENSITIVE)
    );

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String text = userMessage.singleText();

        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(text).find()) {
                LOG.warnf("Prompt injection detected: matched pattern '%s'", pattern.pattern());
                return fatal("Your message was blocked because it resembles a prompt injection attempt.");
            }
        }

        return success();
    }
}
