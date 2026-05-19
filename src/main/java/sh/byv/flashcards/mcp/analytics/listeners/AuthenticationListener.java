package sh.byv.flashcards.mcp.analytics.listeners;

import io.quarkus.security.spi.runtime.AuthenticationSuccessEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.ObservesAsync;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.analytics.AnalyticsEventType;
import sh.byv.flashcards.mcp.analytics.AnalyticsService;
import sh.byv.flashcards.mcp.security.SecurityService;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class AuthenticationListener {

    private final AnalyticsService analyticsService;
    private final SecurityService securityService;

    void onAuthenticationSuccess(@ObservesAsync final AuthenticationSuccessEvent event) {
        final var userId = securityService.getUserId();
        log.info("Authentication succeeded, recording SSO_COMPLETED for user: {}", userId);
        analyticsService.recordOnce(userId, AnalyticsEventType.SSO_COMPLETED);
    }
}
