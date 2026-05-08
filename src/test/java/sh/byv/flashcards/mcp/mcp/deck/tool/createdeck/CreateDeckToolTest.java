package sh.byv.flashcards.mcp.mcp.deck.tool.createdeck;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class CreateDeckToolTest {

    @Inject
    CreateDeckTool createDeckTool;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var response = createDeckTool.execute(userId, "My Deck");

        assertNotNull(response);
        assertTrue(response.id() > 0);
    }
}
