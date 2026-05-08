package sh.byv.flashcards.mcp.mcp.deck.resource.deck;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class DeckResource {

    private final DeckService deckService;

    public DeckContent execute(final String userId, final long deckId) {
        final var deck = deckService.findByIdAndUserId(userId, deckId);
        final var counts = deckService.cardCountsForDeck(userId, deck.getId());
        return DeckContent.from(deck, counts);
    }
}
