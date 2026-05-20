package sh.byv.flashcards.mcp.review.reviewcard;

import sh.byv.flashcards.mcp.review.getnextcard.GetNextCardResponse;

public record ReviewCardResponse(boolean reviewed, GetNextCardResponse nextCard) {
}
