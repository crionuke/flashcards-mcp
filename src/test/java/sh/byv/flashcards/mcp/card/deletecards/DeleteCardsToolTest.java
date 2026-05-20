package sh.byv.flashcards.mcp.mcp.card.deletecards;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import sh.byv.flashcards.mcp.mcp.card.createcards.NewCard;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class DeleteCardsToolTest {

    @Inject
    DeleteCardsTool deleteCardsTool;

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
        final var c1 = created.get(0);
        final var c2 = created.get(1);

        final var response = deleteCardsTool.execute(userId, List.of(c1.getId(), c2.getId()));

        assertNotNull(response);
        assertTrue(response.deleted());
        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c1.getId()));
        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c2.getId()));
    }
}
