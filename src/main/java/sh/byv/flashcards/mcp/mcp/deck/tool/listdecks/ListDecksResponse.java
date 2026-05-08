package sh.byv.flashcards.mcp.mcp.deck.tool.listdecks;

import sh.byv.flashcards.mcp.deck.DeckCardCount;
import sh.byv.flashcards.mcp.deck.DeckEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record ListDecksResponse(int size, List<Item> decks) {

    public static ListDecksResponse from(final List<DeckEntity> decks, final Map<Long, DeckCardCount> cardCounts) {
        final var items = decks.stream()
                .map(deck -> Item.from(deck, cardCounts.getOrDefault(deck.getId(),
                        new DeckCardCount(deck.getId(), 0L, 0L))))
                .toList();
        return new ListDecksResponse(items.size(), items);
    }

    public record Item(long id, String name, long cardCount, long dueCards, OffsetDateTime createdAt,
                       OffsetDateTime lastPopulatedAt, OffsetDateTime lastReviewedAt) {

        public static Item from(final DeckEntity deck, final DeckCardCount counts) {
            return new Item(deck.getId(), deck.getName(), counts.cardCount(), counts.dueCards(),
                    deck.getCreatedAt(), deck.getLastPopulatedAt(), deck.getLastReviewedAt());
        }
    }
}
