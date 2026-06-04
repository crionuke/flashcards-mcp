package sh.byv.flashcards.mcp.mcp;

import io.quarkiverse.mcp.server.McpConnection;
import io.quarkiverse.mcp.server.Notification;
import io.quarkiverse.mcp.server.Notification.Type;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.achievement.AchievementService;
import sh.byv.flashcards.mcp.achievement.AchievementType;
import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.seed.SeedService;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class McpListener {

    private final AchievementService achievementService;
    private final SecurityService securityService;
    private final SeedService seedService;

    @Notification(Type.INITIALIZED)
    void onInitialized(final McpConnection connection) {
        securityService.findUserId().ifPresent(userId -> {
            if (achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED)) {
                if (seedService.shouldSeed(securityService.getUserEmail())) {
                    seedService.populate(userId);
                }
            }
        });
    }
}
