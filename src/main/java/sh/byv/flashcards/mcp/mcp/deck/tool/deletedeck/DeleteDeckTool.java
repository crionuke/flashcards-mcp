package sh.byv.flashcards.mcp.mcp.deck.tool.deletedeck;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class DeleteDeckTool {

    private final DeckService deckService;

    public DeleteDeckResponse execute(final String userId, final long deckId) {
        deckService.delete(userId, deckId);
        return new DeleteDeckResponse(true);
    }
}
