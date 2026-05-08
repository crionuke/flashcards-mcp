package sh.byv.flashcards.mcp.mcp.review.getnextcard;

import sh.byv.flashcards.mcp.card.CardEntity;

import java.time.OffsetDateTime;

public record GetNextCardResponse(long id, String front, String back, OffsetDateTime lastReviewedAt) {

    public static GetNextCardResponse from(final CardEntity card) {
        return new GetNextCardResponse(
                card.getId(), card.getFront(), card.getBack(), card.getLastReviewedAt());
    }
}
