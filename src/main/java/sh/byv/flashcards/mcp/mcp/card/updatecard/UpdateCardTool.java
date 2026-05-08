package sh.byv.flashcards.mcp.mcp.card.updatecard;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class UpdateCardTool {

    private final CardService cardService;

    public UpdateCardResponse execute(final String userId, final long cardId, final String front, final String back) {
        cardService.update(userId, cardId, front, back);
        return new UpdateCardResponse(true);
    }
}
