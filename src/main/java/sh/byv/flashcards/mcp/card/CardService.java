package sh.byv.flashcards.mcp.card;

import sh.byv.flashcards.mcp.achievement.AchievementService;
import sh.byv.flashcards.mcp.achievement.AchievementType;
import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.exception.BadRequestException;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import sh.byv.flashcards.mcp.fsrs.FsrsService;
import sh.byv.flashcards.mcp.fsrs.Rating;
import sh.byv.flashcards.mcp.mcp.card.createcards.NewCard;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class CardService {

    private static final int MAX_BATCH_SIZE = 1024;

    private final CardRepository cardRepository;
    private final DeckService deckService;
    private final FsrsService fsrsService;
    private final AchievementService achievementService;

    public List<CardEntity> createMany(final String userId, final Long deckId, final List<NewCard> cards) {
        if (cards.isEmpty()) {
            throw new BadRequestException("cards must not be empty");
        }
        if (cards.size() > MAX_BATCH_SIZE) {
            throw new BadRequestException("cards size exceeds limit: " + MAX_BATCH_SIZE);
        }
        final var deck = deckService.findByIdAndUserId(userId, deckId);
        final var created = cards.stream()
                .map(input -> {
                    final var card = new CardEntity(deck, input.front(), input.back());
                    cardRepository.persist(card);
                    return card;
                })
                .toList();
        deckService.markPopulated(deck);
        log.info("Created {} cards in deck: {}", created.size(), deckId);
        return created;
    }

    public List<CardEntity> findAllByDeckId(final String userId, final Long deckId) {
        deckService.findByIdAndUserId(userId, deckId);
        return cardRepository.findByDeckIdAndUserId(userId, deckId);
    }

    public CardEntity findByIdAndUserId(final String userId, final Long id) {
        return cardRepository.findByIdAndUserId(userId, id)
                .orElseThrow(() -> new NotFoundException("Card not found: " + id));
    }

    public void deleteMany(final String userId, final List<Long> ids) {
        if (ids.isEmpty()) {
            throw new BadRequestException("cardIds must not be empty");
        }
        if (ids.size() > MAX_BATCH_SIZE) {
            throw new BadRequestException("cardIds size exceeds limit: " + MAX_BATCH_SIZE);
        }
        final var distinctIds = ids.stream().distinct().toList();
        distinctIds.forEach(id -> {
            final var card = findByIdAndUserId(userId, id);
            cardRepository.delete(card);
        });
        log.info("Deleted {} cards", distinctIds.size());
    }

    public Optional<CardEntity> findNextDue(final String userId, final Long deckId) {
        deckService.findByIdAndUserId(userId, deckId);
        return cardRepository.findNextDue(userId, deckId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    public CardEntity review(final String userId, final Long cardId, final Rating rating) {
        final var card = findByIdAndUserId(userId, cardId);
        fsrsService.apply(card, rating);
        card.setLastReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));
        card.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        deckService.markReviewed(card.getDeck());
        log.info("Reviewed card: {} with rating: {}", cardId, rating);
        achievementService.unlock(userId, AchievementType.FIRST_REVIEW_COMPLETED);
        return card;
    }
}
