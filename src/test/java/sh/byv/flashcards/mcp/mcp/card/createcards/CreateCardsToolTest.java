package sh.byv.flashcards.mcp.mcp.card.createcards;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
@Transactional
class CreateCardsToolTest {

    @Inject
    CreateCardsTool createCardsTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");

        final var response = createCardsTool.execute(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2")));

        assertNotNull(response);
        assertEquals(2, response.ids().size());
        assertEquals(2, cardService.findAllByDeckId(userId, deck.getId()).size());
    }
}
