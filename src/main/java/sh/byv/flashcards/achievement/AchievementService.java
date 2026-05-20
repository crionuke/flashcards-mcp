package sh.byv.flashcards.achievement;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.posthog.PosthogService;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final PosthogService posthogService;

    public void unlock(final String userId, final AchievementType type) {
        if (achievementRepository.unlock(userId, type)) {
            log.info("Unlocked achievement: {} for user: {}", type, userId);
            posthogService.capture(userId, type.getEventName());
        }
    }
}
