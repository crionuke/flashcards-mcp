package sh.byv.flashcards.mcp.posthog;

import com.posthog.java.PostHog;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Startup
@ApplicationScoped
public class PosthogService {

    private final PostHog postHog;

    private static PostHog createPostHog(final PosthogConfig config) {
        if (!config.enabled() || config.server().isEmpty()) {
            log.info("PostHog is disabled or not configured");
            return null;
        }
        final var server = config.server().get();
        log.info("PostHog enabled, host={}", server.host());
        return new PostHog.Builder(server.apiKey()).host(server.host()).build();
    }

    public PosthogService(final PosthogConfig posthogConfig) {
        this.postHog = createPostHog(posthogConfig);
    }

    public void capture(final String userId, final String eventName) {
        if (postHog == null) {
            return;
        }

        try {
            postHog.capture(userId, eventName);
            log.info("Captured event {} for user {}", eventName, userId);
        } catch (final Exception e) {
            log.error("PostHog capture failed, event={}, user={}", eventName, userId, e);
        }
    }

    @PreDestroy
    void shutdown() {
        if (postHog != null) {
            log.info("Shutting down PostHog");
            postHog.shutdown();
        }
    }
}
