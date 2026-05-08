package sh.byv.flashcards.mcp.mcp.card.listcards;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class ListCardsTool {

    private final CardService cardService;

    public ListCardsResponse execute(final String userId, final long deckId) {
        final var cards = cardService.findAllByDeckId(userId, deckId);
        return ListCardsResponse.from(cards);
    }
}
