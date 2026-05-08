package sh.byv.flashcards.mcp.mcp.deck.tool.createdeck;

import sh.byv.flashcards.mcp.deck.DeckEntity;

public record CreateDeckResponse(long id) {

    public static CreateDeckResponse from(final DeckEntity deck) {
        return new CreateDeckResponse(deck.getId());
    }
}
