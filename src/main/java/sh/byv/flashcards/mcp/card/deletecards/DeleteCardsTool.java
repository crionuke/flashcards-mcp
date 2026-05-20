package sh.byv.flashcards.mcp.mcp.card.deletecards;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class DeleteCardsTool {

    private final CardService cardService;

    public DeleteCardsResponse execute(final String userId, final List<Long> cardIds) {
        cardService.deleteMany(userId, cardIds);
        return new DeleteCardsResponse(true);
    }
}
