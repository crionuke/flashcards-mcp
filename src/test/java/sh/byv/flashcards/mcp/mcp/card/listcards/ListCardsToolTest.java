package sh.byv.flashcards.mcp.mcp.card.listcards;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class ListCardsToolTest {

    @Inject
    ListCardsTool listCardsTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        cardService.create(userId, deck.getId(), "Q1", "A1");
        cardService.create(userId, deck.getId(), "Q2", "A2");

        final var response = listCardsTool.execute(userId, deck.getId());

        assertNotNull(response);
        assertEquals(2, response.cards().size());
        assertTrue(response.cards().stream().anyMatch(c -> c.front().equals("Q1")));
        assertTrue(response.cards().stream().anyMatch(c -> c.front().equals("Q2")));
    }
}
