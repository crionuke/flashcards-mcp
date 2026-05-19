package sh.byv.flashcards.mcp.analytics;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
class AnalyticsEventRepository implements PanacheRepository<AnalyticsEventEntity> {

    boolean recordIfFirst(final String userId, final AnalyticsEventType type) {
        final var rows = getEntityManager().createNativeQuery(
                        "insert into flashcards_analytics_event (user_id, type) "
                                + "values (?1, ?2) on conflict (user_id, type) do nothing")
                .setParameter(1, userId)
                .setParameter(2, type.name())
                .executeUpdate();
        return rows > 0;
    }
}
