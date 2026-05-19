package sh.byv.flashcards.mcp.analytics;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@Transactional
class AnalyticsServiceTest {

    @Inject
    AnalyticsService analyticsService;

    @Inject
    AnalyticsEventRepository analyticsEventRepository;

    @Test
    void recordOnce_recordsFirstEvent() {
        final var userId = UUID.randomUUID().toString();

        analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);

        assertEquals(1L, analyticsEventRepository.count("userId = ?1 and type = ?2",
                userId, AnalyticsEventType.CONNECTOR_CONNECTED));
    }

    @Test
    void recordOnce_isIdempotentForSameUserAndType() {
        final var userId = UUID.randomUUID().toString();

        analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);
        analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);
        analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);

        assertEquals(1L, analyticsEventRepository.count("userId = ?1 and type = ?2",
                userId, AnalyticsEventType.CONNECTOR_CONNECTED));
    }

    @Test
    void recordOnce_recordsDifferentTypesForSameUser() {
        final var userId = UUID.randomUUID().toString();

        analyticsService.recordOnce(userId, AnalyticsEventType.CONNECTOR_CONNECTED);
        analyticsService.recordOnce(userId, AnalyticsEventType.FIRST_DECK_CREATED);
        analyticsService.recordOnce(userId, AnalyticsEventType.FIRST_REVIEW_COMPLETED);

        assertEquals(3L, analyticsEventRepository.count("userId = ?1", userId));
    }

    @Test
    void recordOnce_recordsSameTypeForDifferentUsers() {
        final var userIdA = UUID.randomUUID().toString();
        final var userIdB = UUID.randomUUID().toString();

        analyticsService.recordOnce(userIdA, AnalyticsEventType.FIRST_REVIEW_COMPLETED);
        analyticsService.recordOnce(userIdB, AnalyticsEventType.FIRST_REVIEW_COMPLETED);

        assertEquals(1L, analyticsEventRepository.count("userId = ?1 and type = ?2",
                userIdA, AnalyticsEventType.FIRST_REVIEW_COMPLETED));
        assertEquals(1L, analyticsEventRepository.count("userId = ?1 and type = ?2",
                userIdB, AnalyticsEventType.FIRST_REVIEW_COMPLETED));
    }
}
