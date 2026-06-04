package sh.byv.flashcards.mcp.achievement;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@Transactional
class AchievementServiceTest {

    @Inject
    AchievementService achievementService;

    @Inject
    AchievementRepository achievementRepository;

    @Test
    void unlock_unlocksFirstAchievement() {
        final var userId = UUID.randomUUID().toString();

        achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);

        assertEquals(1L, achievementRepository.count("userId = ?1 and type = ?2",
                userId, AchievementType.CONNECTOR_CONNECTED));
    }

    @Test
    void unlock_isIdempotentForSameUserAndType() {
        final var userId = UUID.randomUUID().toString();

        achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);
        achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);
        achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);

        assertEquals(1L, achievementRepository.count("userId = ?1 and type = ?2",
                userId, AchievementType.CONNECTOR_CONNECTED));
    }

    @Test
    void unlock_unlocksDifferentTypesForSameUser() {
        final var userId = UUID.randomUUID().toString();

        achievementService.unlock(userId, AchievementType.CONNECTOR_CONNECTED);
        achievementService.unlock(userId, AchievementType.FIRST_DECK_CREATED);
        achievementService.unlock(userId, AchievementType.FIRST_REVIEW_COMPLETED);

        assertEquals(3L, achievementRepository.count("userId = ?1", userId));
    }

    @Test
    void unlock_unlocksSameTypeForDifferentUsers() {
        final var userIdA = UUID.randomUUID().toString();
        final var userIdB = UUID.randomUUID().toString();

        achievementService.unlock(userIdA, AchievementType.FIRST_REVIEW_COMPLETED);
        achievementService.unlock(userIdB, AchievementType.FIRST_REVIEW_COMPLETED);

        assertEquals(1L, achievementRepository.count("userId = ?1 and type = ?2",
                userIdA, AchievementType.FIRST_REVIEW_COMPLETED));
        assertEquals(1L, achievementRepository.count("userId = ?1 and type = ?2",
                userIdB, AchievementType.FIRST_REVIEW_COMPLETED));
    }
}
