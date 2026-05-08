package sh.byv.flashcards.mcp.mcp.card.searchcards;

import sh.byv.flashcards.mcp.card.CardEntity;
import sh.byv.flashcards.mcp.card.CardSearchResult;

import java.time.OffsetDateTime;
import java.util.List;

public record SearchCardsResponse(List<Item> cards, boolean truncated) {

    public static SearchCardsResponse from(final CardSearchResult result) {
        return new SearchCardsResponse(
                result.cards().stream().map(Item::from).toList(),
                result.truncated());
    }

    public record Item(long id,
                       String front,
                       String back,
                       long deckId,
                       String deckName,
                       OffsetDateTime lastReviewedAt) {

        public static Item from(final CardEntity card) {
            return new Item(card.getId(),
                    card.getFront(),
                    card.getBack(),
                    card.getDeck().getId(),
                    card.getDeck().getName(),
                    card.getLastReviewedAt());
        }
    }
}
