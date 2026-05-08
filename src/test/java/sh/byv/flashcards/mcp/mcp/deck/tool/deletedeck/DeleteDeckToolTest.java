package sh.byv.flashcards.mcp.mcp.deck.tool.deletedeck;

import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class DeleteDeckToolTest {

    @Inject
    DeleteDeckTool deleteDeckTool;

    @Inject
    DeckService deckService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "To Delete");

        final var response = deleteDeckTool.execute(userId, deck.getId());

        assertNotNull(response);
        assertTrue(response.deleted());
        assertThrows(NotFoundException.class, () -> deckService.findByIdAndUserId(userId, deck.getId()));
    }
}
