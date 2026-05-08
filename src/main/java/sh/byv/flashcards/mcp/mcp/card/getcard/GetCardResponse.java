package sh.byv.flashcards.mcp.mcp.card.getcard;

import sh.byv.flashcards.mcp.card.CardEntity;
import sh.byv.flashcards.mcp.card.CardState;

import java.time.OffsetDateTime;

public record GetCardResponse(
        long id,
        String front,
        String back,
        CardState state,
        OffsetDateTime dueDate,
        OffsetDateTime lastReviewedAt) {

    public static GetCardResponse from(final CardEntity card) {
        return new GetCardResponse(
                card.getId(),
                card.getFront(),
                card.getBack(),
                card.getState(),
                card.getDueDate(),
                card.getLastReviewedAt());
    }
}
