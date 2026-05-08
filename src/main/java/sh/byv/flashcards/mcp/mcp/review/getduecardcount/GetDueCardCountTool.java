package sh.byv.flashcards.mcp.mcp.review.getduecardcount;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class GetDueCardCountTool {

    private final CardService cardService;

    public GetDueCardCountResponse execute(final String userId, final long deckId) {
        final var count = cardService.countDue(userId, deckId);
        return new GetDueCardCountResponse(count);
    }
}
