package sh.byv.flashcards.mcp.mcp.deck.resource.deck;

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
class DeckResourceTest {

    @Inject
    DeckResource deckResource;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Target Deck");

        final var response = deckResource.execute(userId, deck.getId());

        assertNotNull(response);
        assertEquals(deck.getId(), response.id());
        assertEquals("Target Deck", response.name());
        assertEquals(0L, response.cardCount());
        assertNotNull(response.createdAt());
    }

    @Test
    void execute_withCards() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Target Deck");
        cardService.create(userId, deck.getId(), "q1", "a1");
        cardService.create(userId, deck.getId(), "q2", "a2");
        cardService.create(userId, deck.getId(), "q3", "a3");

        final var response = deckResource.execute(userId, deck.getId());

        assertEquals(3L, response.cardCount());
    }
}
