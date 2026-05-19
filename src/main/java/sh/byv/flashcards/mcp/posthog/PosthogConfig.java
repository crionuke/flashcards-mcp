package sh.byv.flashcards.mcp.posthog;

import io.smallrye.config.ConfigMapping;

import java.util.Optional;

@ConfigMapping(prefix = "flashcards.posthog")
public interface PosthogConfig {

    boolean enabled();

    Optional<PosthogServer> server();

    interface PosthogServer {
        String host();

        String apiKey();
    }
}
