package sh.byv.flashcards.page;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "flashcards.page")
public interface PageConfig {

    String connectorInstallUrl();

    String mcpServerUrl();
}
