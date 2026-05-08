package sh.byv.flashcards.mcp.mcp.card.updatecard;

import sh.byv.flashcards.mcp.card.CardService;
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
class UpdateCardToolTest {

    @Inject
    UpdateCardTool updateCardTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        final var card = cardService.create(userId, deck.getId(), "Old Q", "Old A");

        final var response = updateCardTool.execute(userId, card.getId(), "New Q", "New A");

        assertNotNull(response);
        assertTrue(response.updated());
    }
}
