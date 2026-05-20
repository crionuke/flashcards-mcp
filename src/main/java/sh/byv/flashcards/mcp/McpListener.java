package sh.byv.flashcards.mcp;

import io.quarkiverse.mcp.server.McpConnection;
import io.quarkiverse.mcp.server.Notification;
import io.quarkiverse.mcp.server.Notification.Type;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.analytics.AnalyticsEventType;
import sh.byv.flashcards.analytics.AnalyticsService;
import sh.byv.flashcards.security.SecurityService;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class McpListener {

    private final AnalyticsService analyticsService;
    private final SecurityService securityService;

    @Notification(Type.INITIALIZED)
    void onInitialized(final McpConnection connection) {
        securityService.findUserId().ifPresent(userId -> {
            log.info("Connector initialized, recording CONNECTOR_CONNECTED for user {}", userId);
            analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);
        });
    }
}
