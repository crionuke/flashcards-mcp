package sh.byv.flashcards.mcp.card;

import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.exception.BadRequestException;
import sh.byv.flashcards.mcp.exception.NotFoundException;
import sh.byv.flashcards.mcp.fsrs.Rating;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class CardServiceTest {

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void createCard() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        final var card = cardService.create(userId, deck.getId(), "What is Java?", "A programming language");

        assertNotNull(card.getId());
        assertEquals(deck.getId(), card.getDeck().getId());
        assertEquals("What is Java?", card.getFront());
        assertEquals("A programming language", card.getBack());
        assertEquals(CardState.NEW, card.getState());
        assertEquals(0.0, card.getStability());
        assertEquals(0.0, card.getDifficulty());
        assertNull(card.getLastReviewedAt());
        assertNotNull(card.getDueDate());
        assertEquals(0, card.getStepIndex());
        assertEquals(0, card.getLapses());
        assertNotNull(deck.getLastPopulatedAt());
    }

    @Test
    void createCard_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        assertThrows(NotFoundException.class,
                () -> cardService.create(otherUserId, deck.getId(), "Front", "Back"));
    }

    @Test
    void findAllByDeckId() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Q1", "A1");
        cardService.create(userId, deck.getId(), "Q2", "A2");

        final var cards = cardService.findAllByDeckId(userId, deck.getId());

        assertEquals(2, cards.size());
    }

    @Test
    void findAllByDeckId_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Q1", "A1");

        assertThrows(NotFoundException.class,
                () -> cardService.findAllByDeckId(otherUserId, deck.getId()));
    }

    @Test
    void findByIdAndUserId() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var created = cardService.create(userId, deck.getId(), "Q", "A");

        final var found = cardService.findByIdAndUserId(userId, created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Q", found.getFront());
    }

    @Test
    void findByIdAndUserId_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var created = cardService.create(userId, deck.getId(), "Q", "A");

        assertThrows(NotFoundException.class,
                () -> cardService.findByIdAndUserId(otherUserId, created.getId()));
    }

    @Test
    void updateCard() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var created = cardService.create(userId, deck.getId(), "Old Q", "Old A");

        final var updated = cardService.update(userId, created.getId(), "New Q", "New A");

        assertEquals("New Q", updated.getFront());
        assertEquals("New A", updated.getBack());
        assertFalse(updated.getUpdatedAt().isBefore(created.getUpdatedAt()));
    }

    @Test
    void createMany() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        final var created = cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2"), new NewCard("Q3", "A3")));

        assertEquals(3, created.size());
        assertEquals("Q1", created.get(0).getFront());
        assertEquals("A1", created.get(0).getBack());
        assertEquals("Q3", created.get(2).getFront());
        assertEquals(3, cardService.findAllByDeckId(userId, deck.getId()).size());
        assertNotNull(deck.getLastPopulatedAt());
    }

    @Test
    void createMany_empty() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        assertThrows(BadRequestException.class,
                () -> cardService.createMany(userId, deck.getId(), List.of()));
    }

    @Test
    void createMany_oversize() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var tooMany = java.util.stream.IntStream.range(0, 1025)
                .mapToObj(i -> new NewCard("Q" + i, "A" + i))
                .toList();

        assertThrows(BadRequestException.class,
                () -> cardService.createMany(userId, deck.getId(), tooMany));
    }

    @Test
    void createMany_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        assertThrows(NotFoundException.class,
                () -> cardService.createMany(otherUserId, deck.getId(), List.of(new NewCard("Q", "A"))));
    }

    @Test
    void deleteMany() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var c1 = cardService.create(userId, deck.getId(), "Q1", "A1");
        final var c2 = cardService.create(userId, deck.getId(), "Q2", "A2");

        cardService.deleteMany(userId, List.of(c1.getId(), c2.getId()));

        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c1.getId()));
        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c2.getId()));
    }

    @Test
    void deleteMany_dedupes() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        cardService.deleteMany(userId, List.of(card.getId(), card.getId()));

        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, card.getId()));
    }

    @Test
    void deleteMany_empty() {
        final var userId = UUID.randomUUID().toString();

        assertThrows(BadRequestException.class, () -> cardService.deleteMany(userId, List.of()));
    }

    @Test
    void deleteMany_oversize() {
        final var userId = UUID.randomUUID().toString();
        final var ids = java.util.stream.LongStream.range(1, 1026).boxed().toList();

        assertThrows(BadRequestException.class, () -> cardService.deleteMany(userId, ids));
    }

    @Test
    void deleteMany_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        assertThrows(NotFoundException.class,
                () -> cardService.deleteMany(otherUserId, List.of(card.getId())));
    }

    @Test
    void findNextDue() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Q1", "A1");
        cardService.create(userId, deck.getId(), "Q2", "A2");

        final var next = cardService.findNextDue(userId, deck.getId());

        assertTrue(next.isPresent());
        assertEquals(CardState.NEW, next.get().getState());
    }

    @Test
    void findNextDue_noneAvailable() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        final var next = cardService.findNextDue(userId, deck.getId());

        assertTrue(next.isEmpty());
    }

    @Test
    void countDue() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Q1", "A1");
        cardService.create(userId, deck.getId(), "Q2", "A2");

        final var count = cardService.countDue(userId, deck.getId());

        assertEquals(2, count);
    }

    @Test
    void reviewCard() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");
        final var originalDueDate = card.getDueDate();
        assertNull(deck.getLastReviewedAt());

        final var reviewed = cardService.review(userId, card.getId(), Rating.GOOD);

        assertNotNull(reviewed.getLastReviewedAt());
        assertTrue(reviewed.getStability() > 0);
        assertTrue(reviewed.getDueDate().isAfter(originalDueDate));
        assertNotNull(deck.getLastReviewedAt());
    }

    @Test
    void reviewCard_again() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        final var reviewed = cardService.review(userId, card.getId(), Rating.AGAIN);

        assertEquals(CardState.LEARNING, reviewed.getState());
        assertEquals(0, reviewed.getStepIndex());
        assertNotNull(reviewed.getLastReviewedAt());
    }

    @Test
    void reviewCard_easy() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.create(userId, deck.getId(), "Q", "A");

        final var reviewed = cardService.review(userId, card.getId(), Rating.EASY);

        assertEquals(CardState.REVIEW, reviewed.getState());
        assertTrue(reviewed.getStability() > 0);
    }

    @Test
    void search_blankQuery() {
        final var userId = UUID.randomUUID().toString();

        assertThrows(BadRequestException.class, () -> cardService.search(userId, "", null));
        assertThrows(BadRequestException.class, () -> cardService.search(userId, "   ", null));
        assertThrows(BadRequestException.class, () -> cardService.search(userId, null, null));
    }

    @Test
    void search_tooShort() {
        final var userId = UUID.randomUUID().toString();

        assertThrows(BadRequestException.class, () -> cardService.search(userId, "a", null));
    }

    @Test
    void search_singleTokenMatchesFrontOrBack() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var inFront = cardService.create(userId, deck.getId(), "What is photosynthesis?", "A plant process");
        final var inBack = cardService.create(userId, deck.getId(), "Plant biology basics", "Photosynthesis converts light");
        cardService.create(userId, deck.getId(), "Unrelated", "Nothing here");

        final var result = cardService.search(userId, "photosynthesis", null);

        assertEquals(2, result.cards().size());
        final var ids = result.cards().stream().map(CardEntity::getId).toList();
        assertTrue(ids.contains(inFront.getId()));
        assertTrue(ids.contains(inBack.getId()));
        assertFalse(result.truncated());
    }

    @Test
    void search_caseInsensitive() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Photosynthesis", "Process");

        final var result = cardService.search(userId, "PHOTOSYNTHESIS", null);

        assertEquals(1, result.cards().size());
    }

    @Test
    void search_multiTokenAnd() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var both = cardService.create(userId, deck.getId(), "Photosynthesis basics", "Uses chlorophyll");
        cardService.create(userId, deck.getId(), "Photosynthesis only", "Plant process");
        cardService.create(userId, deck.getId(), "Chlorophyll only", "Green pigment");

        final var result = cardService.search(userId, "photosynthesis chlorophyll", null);

        assertEquals(1, result.cards().size());
        assertEquals(both.getId(), result.cards().get(0).getId());
    }

    @Test
    void search_acrossDecks() {
        final var userId = UUID.randomUUID().toString();
        final var deck1 = deckService.create(userId, "Deck One");
        final var deck2 = deckService.create(userId, "Deck Two");
        cardService.create(userId, deck1.getId(), "Photosynthesis in deck one", "A");
        cardService.create(userId, deck2.getId(), "Photosynthesis in deck two", "B");

        final var result = cardService.search(userId, "photosynthesis", null);

        assertEquals(2, result.cards().size());
    }

    @Test
    void search_filteredByDeckId() {
        final var userId = UUID.randomUUID().toString();
        final var deck1 = deckService.create(userId, "Deck One");
        final var deck2 = deckService.create(userId, "Deck Two");
        final var inDeck1 = cardService.create(userId, deck1.getId(), "Photosynthesis", "A");
        cardService.create(userId, deck2.getId(), "Photosynthesis", "B");

        final var result = cardService.search(userId, "photosynthesis", deck1.getId());

        assertEquals(1, result.cards().size());
        assertEquals(inDeck1.getId(), result.cards().get(0).getId());
    }

    @Test
    void search_deckIdWrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");

        assertThrows(NotFoundException.class,
                () -> cardService.search(otherUserId, "anything", deck.getId()));
    }

    @Test
    void search_isolatesUsers() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var ownDeck = deckService.create(userId, "Mine");
        final var otherDeck = deckService.create(otherUserId, "Theirs");
        cardService.create(userId, ownDeck.getId(), "Photosynthesis mine", "A");
        cardService.create(otherUserId, otherDeck.getId(), "Photosynthesis theirs", "B");

        final var result = cardService.search(userId, "photosynthesis", null);

        assertEquals(1, result.cards().size());
        assertEquals("Photosynthesis mine", result.cards().get(0).getFront());
    }

    @Test
    void search_orderedByCreatedAtDesc() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var first = cardService.create(userId, deck.getId(), "match one", "A");
        final var second = cardService.create(userId, deck.getId(), "match two", "B");
        final var third = cardService.create(userId, deck.getId(), "match three", "C");

        final var result = cardService.search(userId, "match", null);

        assertEquals(3, result.cards().size());
        assertEquals(third.getId(), result.cards().get(0).getId());
        assertEquals(second.getId(), result.cards().get(1).getId());
        assertEquals(first.getId(), result.cards().get(2).getId());
    }

    @Test
    void search_truncationFlag() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        java.util.stream.IntStream.range(0, 101)
                .forEach(i -> cardService.create(userId, deck.getId(), "match " + i, "A"));

        final var result = cardService.search(userId, "match", null);

        assertEquals(100, result.cards().size());
        assertTrue(result.truncated());
    }

    @Test
    void search_noTruncationAtCap() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        java.util.stream.IntStream.range(0, 100)
                .forEach(i -> cardService.create(userId, deck.getId(), "match " + i, "A"));

        final var result = cardService.search(userId, "match", null);

        assertEquals(100, result.cards().size());
        assertFalse(result.truncated());
    }

    @Test
    void search_wildcardCharsAreLiteral() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var withPercent = cardService.create(userId, deck.getId(), "Score is 100%", "Top mark");
        cardService.create(userId, deck.getId(), "Score is fine", "OK");

        final var result = cardService.search(userId, "100%", null);

        assertEquals(1, result.cards().size());
        assertEquals(withPercent.getId(), result.cards().get(0).getId());
    }

    @Test
    void search_underscoreIsLiteral() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var withUnderscore = cardService.create(userId, deck.getId(), "snake_case", "naming");
        cardService.create(userId, deck.getId(), "snakeXcase", "other");

        final var result = cardService.search(userId, "snake_case", null);

        assertEquals(1, result.cards().size());
        assertEquals(withUnderscore.getId(), result.cards().get(0).getId());
    }

    @Test
    void search_noMatches() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.create(userId, deck.getId(), "Photosynthesis", "Plant");

        final var result = cardService.search(userId, "mitochondria", null);

        assertTrue(result.cards().isEmpty());
        assertFalse(result.truncated());
    }
}
