package sh.byv.flashcards.mcp.mcp.review.getduecardcount;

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

@QuarkusTest
@Transactional
class GetDueCardCountToolTest {

    @Inject
    GetDueCardCountTool getDueCardCountTool;

    @Inject
    DeckService deckService;

    @Inject
    CardService cardService;

    @Test
    void execute() {
        final var userId = UUID.randomUUID().toString();
        final var deck = deckService.create(userId, "Deck");
        cardService.createMany(userId, deck.getId(),
                List.of(new NewCard("Q1", "A1"), new NewCard("Q2", "A2")));

        final var response = getDueCardCountTool.execute(userId, deck.getId());

        assertNotNull(response);
        assertEquals(2L, response.count());
    }
}
