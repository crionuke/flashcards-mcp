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
    void findAllByDeckId() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q1", "A1")));
        cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q2", "A2")));

        final var cards = cardService.findAllByDeckId(userId, deck.getId());

        assertEquals(2, cards.size());
    }

    @Test
    void findAllByDeckId_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q1", "A1")));

        assertThrows(NotFoundException.class,
                () -> cardService.findAllByDeckId(otherUserId, deck.getId()));
    }

    @Test
    void findByIdAndUserId() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var created = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

        final var found = cardService.findByIdAndUserId(userId, created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Q", found.getFront());
    }

    @Test
    void findByIdAndUserId_wrongUser() {
        final var userId = UUID.randomUUID().toString();
        final var otherUserId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var created = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

        assertThrows(NotFoundException.class,
                () -> cardService.findByIdAndUserId(otherUserId, created.getId()));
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
        final var created = cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2")));
        final var c1 = created.get(0);
        final var c2 = created.get(1);

        cardService.deleteMany(userId, List.of(c1.getId(), c2.getId()));

        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c1.getId()));
        assertThrows(NotFoundException.class, () -> cardService.findByIdAndUserId(userId, c2.getId()));
    }

    @Test
    void deleteMany_dedupes() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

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
        final var card = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

        assertThrows(NotFoundException.class,
                () -> cardService.deleteMany(otherUserId, List.of(card.getId())));
    }

    @Test
    void findNextDue() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2")));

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
    void reviewCard() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);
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
        final var card = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

        final var reviewed = cardService.review(userId, card.getId(), Rating.AGAIN);

        assertEquals(CardState.LEARNING, reviewed.getState());
        assertEquals(0, reviewed.getStepIndex());
        assertNotNull(reviewed.getLastReviewedAt());
    }

    @Test
    void reviewCard_easy() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Test Deck");
        final var card = cardService.createMany(userId, deck.getId(), List.of(new NewCard("Q", "A"))).get(0);

        final var reviewed = cardService.review(userId, card.getId(), Rating.EASY);

        assertEquals(CardState.REVIEW, reviewed.getState());
        assertTrue(reviewed.getStability() > 0);
    }

}
