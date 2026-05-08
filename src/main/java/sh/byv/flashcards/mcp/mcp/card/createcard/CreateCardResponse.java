package sh.byv.flashcards.mcp.mcp.card.createcard;

import sh.byv.flashcards.mcp.card.CardEntity;

public record CreateCardResponse(long id) {

    public static CreateCardResponse from(final CardEntity card) {
        return new CreateCardResponse(card.getId());
    }
}
