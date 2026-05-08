package sh.byv.flashcards.mcp.mcp.deck.tool.updatedeck;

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
class UpdateDeckToolTest {

    @Inject
    UpdateDeckTool updateDeckTool;

    @Inject
    DeckService deckService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Old Name");

        final var response = updateDeckTool.execute(userId, deck.getId(), "New Name");

        assertNotNull(response);
        assertTrue(response.updated());
    }
}
