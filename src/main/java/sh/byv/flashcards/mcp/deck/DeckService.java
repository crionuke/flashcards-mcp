package sh.byv.flashcards.mcp.deck;

import sh.byv.flashcards.mcp.achievement.AchievementService;
import sh.byv.flashcards.mcp.achievement.AchievementType;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class DeckService {

    private final AchievementService achievementService;
    private final DeckRepository deckRepository;

    public DeckEntity create(final String userId, final String name) {
        final var deck = new DeckEntity(userId, name);
        deckRepository.persist(deck);
        log.info("Created deck: {}", deck.getId());
        achievementService.unlock(userId, AchievementType.FIRST_DECK_CREATED);
        return deck;
    }

    public List<DeckEntity> findAllByUserId(final String userId) {
        return deckRepository.findByUserId(userId);
    }

    public Map<Long, DeckCardCount> cardCountsByUserDecks(final String userId) {
        return deckRepository.cardCountsByUserDecks(userId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public DeckEntity findByIdAndUserId(final String userId, final Long id) {
        return deckRepository.findByUserIdAndId(userId, id)
                .orElseThrow(() -> new NotFoundException("Deck not found: " + id));
    }

    public void delete(final String userId, final Long id) {
        final var deck = findByIdAndUserId(userId, id);
        deckRepository.delete(deck);
        log.info("Deleted deck: {}", id);
    }

    public void markPopulated(final DeckEntity deck) {
        deck.setLastPopulatedAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void markReviewed(final DeckEntity deck) {
        deck.setLastReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));
    }
}
