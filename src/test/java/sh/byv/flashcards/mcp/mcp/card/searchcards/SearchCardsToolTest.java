package sh.byv.flashcards.mcp.mcp.card.searchcards;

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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
@Transactional
class SearchCardsToolTest {

    @Inject
    SearchCardsTool searchCardsTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Photosynthesis", "Plant process"),
                        new NewCard("Mitochondria", "Cell powerhouse")));

        final var response = searchCardsTool.execute(userId, "photosynthesis", null);

        assertNotNull(response);
        assertEquals(1, response.cards().size());
        assertEquals("Photosynthesis", response.cards().get(0).front());
        assertEquals(deck.getId(), response.cards().get(0).deckId());
        assertEquals("Deck", response.cards().get(0).deckName());
        assertFalse(response.truncated());
    }
}
