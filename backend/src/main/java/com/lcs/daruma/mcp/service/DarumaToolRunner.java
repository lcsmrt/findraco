package com.lcs.daruma.mcp.service;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.security.CurrentPlayerArgumentResolver;
import com.lcs.daruma.shared.security.PlayerRef;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Runs one tool call for every tool: reads the caller from the access token, takes a call from the caller's rate
 * limit, turns the body's result into the JSON Claude reads and every failure into an error result carrying the rule's
 * message (Portuguese, as the spec words it), and writes the one log line of the call: tool, player, outcome and
 * duration. The arguments and the result are never logged.
 */
@Component
public class DarumaToolRunner {

    private static final Logger log = LoggerFactory.getLogger(DarumaToolRunner.class);

    private final DarumaRateLimiter rateLimiter;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public DarumaToolRunner(DarumaRateLimiter rateLimiter, ObjectMapper objectMapper, Clock clock) {
        this.rateLimiter = rateLimiter;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /** A tool body: works for the caller and returns what Claude reads as JSON. */
    @FunctionalInterface
    public interface Call {
        Object run(PlayerRef player);
    }

    public CallToolResult run(String tool, Call call) {
        Instant start = clock.instant();
        String outcome = "ok";
        String player = null;
        try {
            PlayerRef caller = CurrentPlayerArgumentResolver.of(
                    SecurityContextHolder.getContext().getAuthentication());
            player = caller.subject();
            if (!rateLimiter.tryConsume(player)) {
                outcome = "rate-limited";
                return failure("Muitas chamadas em pouco tempo. Tente de novo em instantes.");
            }
            return success(call.run(caller));
        } catch (DarumaException exception) {
            outcome = "error";
            return failure(exception.getMessage());
        } catch (RuntimeException exception) {
            outcome = "failed";
            String requestId = String.valueOf(MDC.get("requestId"));
            log.error("Daruma tool {} failed (ref {})", tool, requestId, exception);
            return failure("Algo deu errado (ref " + requestId + ").");
        } finally {
            log.info(
                    "Daruma tool={} player={} outcome={} durationMs={}",
                    tool,
                    player,
                    outcome,
                    Duration.between(start, clock.instant()).toMillis());
        }
    }

    private CallToolResult success(Object result) {
        return CallToolResult.builder()
                .addTextContent(objectMapper.writeValueAsString(result))
                .build();
    }

    private static CallToolResult failure(String message) {
        return CallToolResult.builder().isError(true).addTextContent(message).build();
    }
}
