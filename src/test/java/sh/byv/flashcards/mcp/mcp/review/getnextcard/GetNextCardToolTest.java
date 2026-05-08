package sh.byv.flashcards.mcp.mcp.review.getnextcard;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
@Transactional
class GetNextCardToolTest {

    @Inject
    GetNextCardTool getNextCardTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        final var response = getNextCardTool.execute(userId, deck.getId());

        assertNotNull(response);
        assertEquals(card.getId(), response.id());
    }
}
