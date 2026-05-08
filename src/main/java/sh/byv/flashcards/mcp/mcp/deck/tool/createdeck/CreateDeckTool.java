package sh.byv.flashcards.mcp.mcp.deck.tool.createdeck;

import sh.byv.flashcards.mcp.deck.DeckService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class CreateDeckTool {

    private final DeckService deckService;

    public CreateDeckResponse execute(final String userId, final String name) {
        final var deck = deckService.create(userId, name);
        return CreateDeckResponse.from(deck);
    }
}
