package sh.byv.flashcards.mcp.mcp.card.createcards;

import sh.byv.flashcards.mcp.card.CardEntity;

import java.util.List;

public record CreateCardsResponse(List<Long> ids) {

    public static CreateCardsResponse from(final List<CardEntity> cards) {
        return new CreateCardsResponse(cards.stream().map(CardEntity::getId).toList());
    }
}
