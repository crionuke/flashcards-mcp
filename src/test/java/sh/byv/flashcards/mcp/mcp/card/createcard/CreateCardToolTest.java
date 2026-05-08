package sh.byv.flashcards.mcp.mcp.card.createcard;

import sh.byv.flashcards.mcp.deck.DeckService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class CreateCardToolTest {

    @Inject
    CreateCardTool createCardTool;

    @Inject
    DeckService deckService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");

        final var response = createCardTool.execute(userId, deck.getId(), "Q", "A");

        assertNotNull(response);
        assertTrue(response.id() > 0);
    }
}
