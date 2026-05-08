package sh.byv.flashcards.mcp.mcp.card.searchcards;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class SearchCardsTool {

    private final CardService cardService;

    public SearchCardsResponse execute(final String userId, final String query, final Long deckId) {
        return SearchCardsResponse.from(cardService.search(userId, query, deckId));
    }
}
