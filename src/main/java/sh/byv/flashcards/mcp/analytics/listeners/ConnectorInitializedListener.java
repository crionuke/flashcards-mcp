package sh.byv.flashcards.mcp.analytics.listeners;

import io.quarkiverse.mcp.server.McpConnection;
import io.quarkiverse.mcp.server.Notification;
import io.quarkiverse.mcp.server.Notification.Type;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.analytics.AnalyticsEventType;
import sh.byv.flashcards.mcp.analytics.AnalyticsService;
import sh.byv.flashcards.mcp.security.SecurityService;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class ConnectorInitializedListener {

    private final SecurityService securityService;
    private final AnalyticsService analyticsService;

    @Notification(Type.INITIALIZED)
    void onInitialized(final McpConnection connection) {
        securityService.findUserId().ifPresentOrElse(
                userId -> {
                    log.info("Connector initialized, recording CONNECTOR_CONNECTED for user: {}", userId);
                    analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);
                },
                () -> log.debug("Initialized notification for unauthenticated connection: {}", connection.id()));
    }
}
