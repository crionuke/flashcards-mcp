package sh.byv.flashcards.mcp.mcp.card.getcard;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class GetCardTool {

    private final CardService cardService;

    public GetCardResponse execute(final String userId, final long cardId) {
        final var card = cardService.findByIdAndUserId(userId, cardId);
        return GetCardResponse.from(card);
    }
}
