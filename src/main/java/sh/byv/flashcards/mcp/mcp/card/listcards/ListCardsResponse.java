package sh.byv.flashcards.mcp.mcp.card.listcards;

import sh.byv.flashcards.mcp.card.CardEntity;
import sh.byv.flashcards.mcp.card.CardState;

import java.time.OffsetDateTime;
import java.util.List;

public record ListCardsResponse(int size, List<Item> cards) {

    public static ListCardsResponse from(final List<CardEntity> cards) {
        final var items = cards.stream().map(Item::from).toList();
        return new ListCardsResponse(items.size(), items);
    }

    public record Item(
            long id,
            String front,
            String back,
            CardState state,
            OffsetDateTime dueDate,
            OffsetDateTime lastReviewedAt) {

        public static Item from(final CardEntity card) {
            return new Item(
                    card.getId(),
                    card.getFront(),
                    card.getBack(),
                    card.getState(),
                    card.getDueDate(),
                    card.getLastReviewedAt());
        }
    }
}
