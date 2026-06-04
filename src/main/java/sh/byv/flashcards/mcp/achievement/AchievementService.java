package sh.byv.flashcards.mcp.achievement;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.posthog.PosthogService;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final PosthogService posthogService;

    public boolean unlock(final String userId, final AchievementType type) {
        final var unlocked = achievementRepository.unlock(userId, type);
        if (unlocked) {
            log.info("Unlocked achievement: {} for user: {}", type, userId);
            posthogService.capture(userId, type.getEventName());
        }
        return unlocked;
    }
}
