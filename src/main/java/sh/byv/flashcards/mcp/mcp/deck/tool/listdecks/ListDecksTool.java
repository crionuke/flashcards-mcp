package sh.byv.flashcards.mcp.mcp.deck.tool.listdecks;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class ListDecksTool {

    private final DeckService deckService;

    public ListDecksResponse execute(final String userId) {
        final var decks = deckService.findAllByUserId(userId);
        final var cardCounts = deckService.cardCountsByUserDecks(userId);
        return ListDecksResponse.from(decks, cardCounts);
    }
}