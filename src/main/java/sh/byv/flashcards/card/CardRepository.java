package sh.byv.flashcards.mcp.card;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
class CardRepository implements PanacheRepository<CardEntity> {

    List<CardEntity> findByDeckIdAndUserId(final String userId, final Long deckId) {
        return list("deck.userId = ?1 and deck.id = ?2", userId, deckId);
    }

    Optional<CardEntity> findByIdAndUserId(final String userId, final Long id) {
        return find("deck.userId = ?1 and id = ?2", userId, id).firstResultOptional();
    }

    Optional<CardEntity> findNextDue(final String userId, final Long deckId, final OffsetDateTime now) {
        return find("deck.userId = ?1 and deck.id = ?2 and dueDate <= ?3 order by dueDate asc",
                userId, deckId, now).firstResultOptional();
    }
}
