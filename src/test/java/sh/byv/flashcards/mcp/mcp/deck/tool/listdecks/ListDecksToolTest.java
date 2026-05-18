package sh.byv.flashcards.mcp.mcp.deck.tool.listdecks;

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
class ListDecksToolTest {

    @Inject
    ListDecksTool listDecksTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deckA = deckService.create(userId, "Deck A");
        deckService.create(userId, "Deck B");
        cardService.createMany(userId, deckA.getId(),
                List.of(new NewCard("q1", "a1"), new NewCard("q2", "a2")));

        final var response = listDecksTool.execute(userId);

        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(2, response.decks().size());
        final var itemA = response.decks().stream()
                .filter(d -> d.name().equals("Deck A")).findFirst().orElseThrow();
        final var itemB = response.decks().stream()
                .filter(d -> d.name().equals("Deck B")).findFirst().orElseThrow();
        assertEquals(2L, itemA.cardCount());
        assertEquals(0L, itemB.cardCount());
    }

    @Test
    void execute_otherUserDecksExcluded() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var myDeck = deckService.create(userId, "Mine");
        final var otherDeck = deckService.create(otherUserId, "Theirs");
        cardService.createMany(userId, myDeck.getId(), List.of(new NewCard("q1", "a1")));
        cardService.createMany(otherUserId, otherDeck.getId(),
                List.of(new NewCard("q2", "a2"), new NewCard("q3", "a3")));

        final var response = listDecksTool.execute(userId);

        assertEquals(1, response.size());
        assertEquals(1, response.decks().size());
        assertTrue(response.decks().stream().allMatch(d -> d.name().equals("Mine")));
        assertEquals(1L, response.decks().get(0).cardCount());
    }
}
