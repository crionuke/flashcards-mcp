package sh.byv.flashcards.mcp.mcp.card.listcards;

import sh.byv.flashcards.mcp.card.CardEntity;

import java.time.OffsetDateTime;
import java.util.List;

public record ListCardsResponse(List<Item> cards) {

    public static ListCardsResponse from(final List<CardEntity> cards) {
        return new ListCardsResponse(cards.stream().map(Item::from).toList());
    }

    public record Item(long id, String front, String back, OffsetDateTime lastReviewedAt) {

        public static Item from(final CardEntity card) {
            return new Item(card.getId(), card.getFront(), card.getBack(), card.getLastReviewedAt());
        }
    }
}
