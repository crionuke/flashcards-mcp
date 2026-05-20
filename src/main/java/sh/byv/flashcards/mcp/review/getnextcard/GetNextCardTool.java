package sh.byv.flashcards.mcp.mcp.review.getnextcard;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class GetNextCardTool {

    private final CardService cardService;

    public GetNextCardResponse execute(final String userId, final long deckId) {
        final var card = cardService.findNextDue(userId, deckId)
                .orElseThrow(() -> new NotFoundException("No cards due for review in deck: " + deckId));
        return GetNextCardResponse.from(card);
    }
}
