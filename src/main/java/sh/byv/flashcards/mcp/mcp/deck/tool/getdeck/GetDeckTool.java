package sh.byv.flashcards.mcp.mcp.deck.tool.getdeck;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class GetDeckTool {

    private final DeckService deckService;

    public GetDeckResponse execute(final String userId, final long deckId) {
        final var deck = deckService.findByIdAndUserId(userId, deckId);
        final var counts = deckService.cardCountsForDeck(userId, deck.getId());
        return GetDeckResponse.from(deck, counts);
    }
}