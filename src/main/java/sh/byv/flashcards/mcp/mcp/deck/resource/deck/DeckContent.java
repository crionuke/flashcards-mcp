package sh.byv.flashcards.mcp.mcp.deck.resource.deck;

import sh.byv.flashcards.mcp.deck.DeckCardCount;
import sh.byv.flashcards.mcp.deck.DeckEntity;

import java.time.OffsetDateTime;

public record DeckContent(long id, String name, long cardCount, long dueCards, OffsetDateTime createdAt,
                          OffsetDateTime lastPopulatedAt, OffsetDateTime lastReviewedAt) {

    public static DeckContent from(final DeckEntity deck, final DeckCardCount counts) {
        return new DeckContent(deck.getId(), deck.getName(), counts.cardCount(), counts.dueCards(),
                deck.getCreatedAt(), deck.getLastPopulatedAt(), deck.getLastReviewedAt());
    }
}
