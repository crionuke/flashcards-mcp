package sh.byv.flashcards.mcp.mcp.card.listcards;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.mcp.card.createcards.NewCard;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.List;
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
        final var created = cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2")));
        final var card1 = created.get(0);
        final var card2 = created.get(1);

        final var response = listCardsTool.execute(userId, deck.getId());

        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(2, response.cards().size());
        assertTrue(response.cards().stream().anyMatch(c ->
                c.front().equals("Q1")
                        && c.state() == card1.getState()
                        && c.dueDate().equals(card1.getDueDate())));
        assertTrue(response.cards().stream().anyMatch(c ->
                c.front().equals("Q2")
                        && c.state() == card2.getState()
                        && c.dueDate().equals(card2.getDueDate())));
    }
}
