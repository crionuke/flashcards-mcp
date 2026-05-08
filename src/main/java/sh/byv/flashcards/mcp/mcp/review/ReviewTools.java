package sh.byv.flashcards.mcp.mcp.review;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.fsrs.Rating;
import sh.byv.flashcards.mcp.mcp.review.getduecardcount.GetDueCardCountTool;
import sh.byv.flashcards.mcp.mcp.review.getduecardcount.GetDueCardCountResponse;
import sh.byv.flashcards.mcp.mcp.review.getnextcard.GetNextCardTool;
import sh.byv.flashcards.mcp.mcp.review.getnextcard.GetNextCardResponse;
import sh.byv.flashcards.mcp.mcp.review.reviewcard.ReviewCardTool;
import sh.byv.flashcards.mcp.mcp.review.reviewcard.ReviewCardResponse;
import sh.byv.flashcards.mcp.mdc.WithMdcId;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.WrapBusinessError;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WithMdcId
@WrapBusinessError
@AllArgsConstructor
public class ReviewTools {

    private final GetDueCardCountTool getDueCardCountTool;
    private final SecurityService securityService;
    private final GetNextCardTool getNextCardTool;
    private final ReviewCardTool reviewCardTool;

    @Tool(description = "Get the next flashcard due for review in a deck")
    GetNextCardResponse getNextCard(@ToolArg(description = "ID of the deck")
                                    @Positive final long deckId) {
        return getNextCardTool.execute(securityService.getUserId(), deckId);
    }

    @Tool(description = "Get the count of flashcards due for review in a deck")
    GetDueCardCountResponse getDueCardCount(@ToolArg(description = "ID of the deck")
                                            @Positive final long deckId) {
        return getDueCardCountTool.execute(securityService.getUserId(), deckId);
    }

    @Tool(description = """
            Submit a flashcard review after the user's recall attempt.
            Returns the next due card from the same deck.""")
    ReviewCardResponse reviewCard(
            @ToolArg(description = "Card ID") @Positive final long cardId,
            @ToolArg(description = """
                    AGAIN — does not match the expected answer.
                    GOOD — partially matches the expected answer.
                    EASY — fully matches the expected answer.
                    """) @NotNull final Rating rating) {
        return reviewCardTool.execute(securityService.getUserId(), cardId, rating);
    }
}
