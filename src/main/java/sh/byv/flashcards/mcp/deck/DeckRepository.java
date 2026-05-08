package sh.byv.flashcards.mcp.deck;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
class DeckRepository implements PanacheRepository<DeckEntity> {

    List<DeckEntity> findByUserId(final String userId) {
        return list("userId", userId);
    }

    Optional<DeckEntity> findByUserIdAndId(final String userId, final Long id) {
        return find("id = ?1 and userId = ?2", id, userId).firstResultOptional();
    }

    Map<Long, DeckCardCount> cardCountsByUserDecks(final String userId, final OffsetDateTime now) {
        return find("from DeckEntity d left join CardEntity c on c.deck = d "
                        + "where d.userId = :userId group by d.id",
                Map.of("userId", userId, "now", now))
                .project(DeckCardCount.class).stream()
                .collect(Collectors.toMap(DeckCardCount::deckId, count -> count));
    }

    DeckCardCount cardCountsForDeck(final String userId, final Long deckId, final OffsetDateTime now) {
        return find("from DeckEntity d left join CardEntity c on c.deck = d "
                        + "where d.userId = :userId and d.id = :deckId group by d.id",
                Map.of("userId", userId, "deckId", deckId, "now", now))
                .project(DeckCardCount.class)
                .firstResult();
    }
}
