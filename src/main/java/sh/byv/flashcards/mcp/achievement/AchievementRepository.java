package sh.byv.flashcards.mcp.achievement;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
class AchievementRepository implements PanacheRepository<AchievementEntity> {

    boolean unlock(final String userId, final AchievementType type) {
        final var rows = getEntityManager().createNativeQuery(
                        "insert into flashcards_achievement (user_id, type) "
                                + "values (?1, ?2) on conflict (user_id, type) do nothing")
                .setParameter(1, userId)
                .setParameter(2, type.name())
                .executeUpdate();
        return rows > 0;
    }
}
