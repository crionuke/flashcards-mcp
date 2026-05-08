package sh.byv.flashcards.mcp.mcp.review.reviewcard;

import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.fsrs.Rating;
import sh.byv.flashcards.mcp.mcp.review.getnextcard.GetNextCardResponse;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class ReviewCardTool {

    private final CardService cardService;

    public ReviewCardResponse execute(final String userId, final long cardId, final Rating rating) {
        final var card = cardService.review(userId, cardId, rating);
        final var nextCard = cardService.findNextDue(userId, card.getDeck().getId())
                .map(GetNextCardResponse::from)
                .orElse(null);
        return new ReviewCardResponse(true, nextCard);
    }
}
