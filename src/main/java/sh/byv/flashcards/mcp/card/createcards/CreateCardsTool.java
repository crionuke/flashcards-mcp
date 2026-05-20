package sh.byv.flashcards.mcp.mcp.card.createcards;

import sh.byv.flashcards.mcp.card.CardService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class CreateCardsTool {

    private final CardService cardService;

    public CreateCardsResponse execute(final String userId, final long deckId, final List<NewCard> cards) {
        final var created = cardService.createMany(userId, deckId, cards);
        return CreateCardsResponse.from(created);
    }
}
