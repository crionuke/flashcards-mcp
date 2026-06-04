package sh.byv.flashcards.mcp.seed;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckEntity;
import sh.byv.flashcards.mcp.deck.DeckService;

import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@Transactional
class SeedServiceTest {

    @Inject
    SeedService seedService;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void shouldSeed_matchesConfiguredEmail() {
        assertTrue(seedService.shouldSeed("user@example.com"));
    }

    @Test
    void shouldSeed_isCaseInsensitive() {
        assertTrue(seedService.shouldSeed("user@example.com"));
    }

    @Test
    void shouldSeed_returnsFalseForUnconfiguredEmail() {
        assertFalse(seedService.shouldSeed("someone@example.com"));
    }

    @Test
    void shouldSeed_returnsFalseForNull() {
        assertFalse(seedService.shouldSeed(null));
    }

    @Test
    void shouldSeed_returnsFalseForBlank() {
        assertFalse(seedService.shouldSeed("   "));
    }

    @Test
    void populate_createsSampleDecksWithAllCards() {
        final var userId = UUID.randomUUID().toString();

        seedService.populate(userId);

        final var decksByName = deckService.findAllByUserId(userId).stream()
                .collect(Collectors.toMap(DeckEntity::getName, d -> d));
        assertEquals(2, decksByName.size());
        assertEquals(20, cardService.findAllByDeckId(userId,
                decksByName.get("World capitals").getId()).size());
        assertEquals(10, cardService.findAllByDeckId(userId,
                decksByName.get("English words").getId()).size());
    }
}
