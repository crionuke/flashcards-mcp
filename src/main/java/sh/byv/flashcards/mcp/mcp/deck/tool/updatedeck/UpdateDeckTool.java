package sh.byv.flashcards.mcp.mcp.deck.tool.updatedeck;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class UpdateDeckTool {

    private final DeckService deckService;

    public UpdateDeckResponse execute(final String userId, final long deckId, final String name) {
        deckService.update(userId, deckId, name);
        return new UpdateDeckResponse(true);
    }
}
