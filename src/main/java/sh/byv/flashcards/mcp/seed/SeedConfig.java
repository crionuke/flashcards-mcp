package sh.byv.flashcards.mcp.seed;

import io.smallrye.config.ConfigMapping;

import java.util.List;

@ConfigMapping(prefix = "flashcards.seed")
public interface SeedConfig {

    List<String> emails();
}
