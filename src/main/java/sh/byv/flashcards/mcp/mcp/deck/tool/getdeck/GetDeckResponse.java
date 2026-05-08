package sh.byv.flashcards.mcp.mcp.deck.tool.getdeck;

import sh.byv.flashcards.mcp.deck.DeckCardCount;
import sh.byv.flashcards.mcp.deck.DeckEntity;

import java.time.OffsetDateTime;

public record GetDeckResponse(long id, String name, long cardCount, long dueCards, OffsetDateTime createdAt,
                              OffsetDateTime lastPopulatedAt, OffsetDateTime lastReviewedAt) {

    public static GetDeckResponse from(final DeckEntity deck, final DeckCardCount counts) {
        return new GetDeckResponse(deck.getId(), deck.getName(), counts.cardCount(), counts.dueCards(),
                deck.getCreatedAt(), deck.getLastPopulatedAt(), deck.getLastReviewedAt());
    }
}
