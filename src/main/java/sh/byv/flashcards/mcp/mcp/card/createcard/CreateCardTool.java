package sh.byv.flashcards.mcp.mcp.card.createcard;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class CreateCardTool {

    private final CardService cardService;

    public CreateCardResponse execute(final String userId, final long deckId, final String front, final String back) {
        final var card = cardService.create(userId, deckId, front, back);
        return CreateCardResponse.from(card);
    }
}
