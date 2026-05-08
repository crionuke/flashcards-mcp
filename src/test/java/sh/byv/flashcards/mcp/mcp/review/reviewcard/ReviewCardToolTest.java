package sh.byv.flashcards.mcp.mcp.review.reviewcard;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.fsrs.Rating;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class ReviewCardToolTest {

    @Inject
    ReviewCardTool reviewCardTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        final var first = cardService.create(userId, deck.getId(), "Q1", "A1");
        final var second = cardService.create(userId, deck.getId(), "Q2", "A2");

        final var response = reviewCardTool.execute(userId, first.getId(), Rating.GOOD);

        assertNotNull(response);
        assertTrue(response.reviewed());
        assertNotNull(response.nextCard());
        assertEquals(second.getId(), response.nextCard().id());
    }

    @Test
    void execute_deckExhausted() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        final var response = reviewCardTool.execute(userId, card.getId(), Rating.GOOD);

        assertNotNull(response);
        assertTrue(response.reviewed());
        assertNull(response.nextCard());
    }
}
