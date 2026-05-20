package sh.byv.flashcards.mcp;

import io.quarkiverse.mcp.server.McpConnection;
import io.quarkiverse.mcp.server.Notification;
import io.quarkiverse.mcp.server.Notification.Type;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.achievement.AchievementService;
import sh.byv.flashcards.achievement.AchievementType;
import sh.byv.flashcards.security.SecurityService;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class McpListener {

    private final AchievementService achievementService;
    private final SecurityService securityService;

    @Notification(Type.INITIALIZED)
    void onInitialized(final McpConnection connection) {
        securityService.findUserId().ifPresent(userId -> {
            log.info("Connector initialized, unlocking CONNECTOR_CONNECTED for user {}", userId);
            achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);
        });
    }
}
