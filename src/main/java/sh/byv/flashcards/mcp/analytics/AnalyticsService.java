package sh.byv.flashcards.mcp.analytics;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.posthog.PosthogService;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class AnalyticsService {

    private final AnalyticsEventRepository analyticsEventRepository;
    private final PosthogService posthogService;

    public void recordOnce(final String userId, final AnalyticsEventType type) {
        if (analyticsEventRepository.recordIfFirst(userId, type)) {
            log.info("Recorded analytics event: {} for user: {}", type, userId);
            posthogService.capture(userId, type.getEventType());
        }
    }
}
