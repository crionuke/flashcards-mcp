package sh.byv.flashcards.mcp.deck;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class DeckServiceTest {

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void createDeck() {
        final var userId = UUID.randomUUID().toString();

        final var deck = deckService.create(userId, "Java Basics");

        assertNotNull(deck.getId());
        assertEquals(userId, deck.getUserId());
        assertEquals("Java Basics", deck.getName());
        assertNotNull(deck.getCreatedAt());
        assertNotNull(deck.getUpdatedAt());
        assertNull(deck.getLastPopulatedAt());
    }

    @Test
    void findAllByUserId() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        deckService.create(userId, "Deck A");
        deckService.create(userId, "Deck B");
        deckService.create(otherUserId, "Deck C");

        final var decks = deckService.findAllByUserId(userId);

        assertEquals(2, decks.size());
        assertTrue(decks.stream().allMatch(d -> d.getUserId().equals(userId)));
    }

    @Test
    void findByIdAndUserId() {
        final var userId = UUID.randomUUID().toString();
        final var created = deckService.create(userId, "My Deck");

        final var found = deckService.findByIdAndUserId(userId, created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("My Deck", found.getName());
    }

    @Test
    void findByIdAndUserId_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var created = deckService.create(userId, "My Deck");

        assertThrows(NotFoundException.class,
                () -> deckService.findByIdAndUserId(otherUserId, created.getId()));
    }

    @Test
    void findByIdAndUserId_notFound() {
        final var userId = UUID.randomUUID().toString();

        assertThrows(NotFoundException.class,
                () -> deckService.findByIdAndUserId(userId, 999L));
    }

    @Test
    void updateDeck() {
        final var userId = UUID.randomUUID().toString();
        final var created = deckService.create(userId, "Old Name");
        final var originalUpdatedAt = created.getUpdatedAt();

        final var updated = deckService.update(userId, created.getId(), "New Name");

        assertEquals("New Name", updated.getName());
        assertFalse(updated.getUpdatedAt().isBefore(originalUpdatedAt));
    }

    @Test
    void deleteDeck() {
        final var userId = UUID.randomUUID().toString();
        final var created = deckService.create(userId, "To Delete");

        deckService.delete(userId, created.getId());

        assertThrows(NotFoundException.class,
                () -> deckService.findByIdAndUserId(userId, created.getId()));
    }

    @Test
    void deleteDeck_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var created = deckService.create(userId, "My Deck");

        assertThrows(NotFoundException.class,
                () -> deckService.delete(otherUserId, created.getId()));
    }

    @Test
    void cardCountsByUserDecks() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deckA = deckService.create(userId, "Deck A");
        final var deckB = deckService.create(userId, "Deck B");
        final var emptyDeck = deckService.create(userId, "Empty");
        final var otherDeck = deckService.create(otherUserId, "Other");
        cardService.create(userId, deckA.getId(), "q1", "a1");
        cardService.create(userId, deckA.getId(), "q2", "a2");
        cardService.create(userId, deckB.getId(), "q3", "a3");
        cardService.create(otherUserId, otherDeck.getId(), "q4", "a4");

        final var counts = deckService.cardCountsByUserDecks(userId);

        assertEquals(3, counts.size());
        assertEquals(2L, counts.get(deckA.getId()).cardCount());
        assertEquals(2L, counts.get(deckA.getId()).dueCards());
        assertEquals(1L, counts.get(deckB.getId()).cardCount());
        assertEquals(1L, counts.get(deckB.getId()).dueCards());
        assertEquals(0L, counts.get(emptyDeck.getId()).cardCount());
        assertEquals(0L, counts.get(emptyDeck.getId()).dueCards());
        assertFalse(counts.containsKey(otherDeck.getId()));
    }

    @Test
    void cardCountsByUserDecks_emptyForUserWithoutDecks() {
        final var userId = UUID.randomUUID().toString();

        final var counts = deckService.cardCountsByUserDecks(userId);

        assertTrue(counts.isEmpty());
    }

    @Test
    void cardCountsForDeck() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        cardService.create(userId, deck.getId(), "q1", "a1");
        cardService.create(userId, deck.getId(), "q2", "a2");

        final var counts = deckService.cardCountsForDeck(userId, deck.getId());

        assertEquals(2L, counts.cardCount());
        assertEquals(2L, counts.dueCards());
    }

    @Test
    void cardCountsForDeck_emptyDeck() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Empty");

        final var counts = deckService.cardCountsForDeck(userId, deck.getId());

        assertEquals(0L, counts.cardCount());
        assertEquals(0L, counts.dueCards());
    }

    @Test
    void cardCountsForDeck_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        cardService.create(userId, deck.getId(), "q1", "a1");

        assertNull(deckService.cardCountsForDeck(otherUserId, deck.getId()));
    }

    @Test
    void markPopulated() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "My Deck");
        assertNull(deck.getLastPopulatedAt());

        deckService.markPopulated(deck);

        assertNotNull(deck.getLastPopulatedAt());
    }

    @Test
    void markReviewed() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "My Deck");
        assertNull(deck.getLastReviewedAt());

        deckService.markReviewed(deck);

        assertNotNull(deck.getLastReviewedAt());
    }
}
