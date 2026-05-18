package sh.byv.flashcards.mcp.mcp.card;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.mcp.card.createcards.NewCard;
import sh.byv.flashcards.mcp.mcp.card.createcards.CreateCardsTool;
import sh.byv.flashcards.mcp.mcp.card.createcards.CreateCardsResponse;
import sh.byv.flashcards.mcp.mcp.card.deletecards.DeleteCardsTool;
import sh.byv.flashcards.mcp.mcp.card.deletecards.DeleteCardsResponse;
import sh.byv.flashcards.mcp.mcp.card.listcards.ListCardsTool;
import sh.byv.flashcards.mcp.mcp.card.listcards.ListCardsResponse;
import sh.byv.flashcards.mcp.mcp.card.searchcards.SearchCardsTool;
import sh.byv.flashcards.mcp.mcp.card.searchcards.SearchCardsResponse;
import sh.byv.flashcards.mcp.mdc.WithMdcId;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.WrapBusinessError;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@WithMdcId
@WrapBusinessError
@AllArgsConstructor
public class CardTools {

    private final SecurityService securityService;
    private final CreateCardsTool createCardsTool;
    private final SearchCardsTool searchCardsTool;
    private final DeleteCardsTool deleteCardsTool;
    private final ListCardsTool listCardsTool;

    @Tool(description = "Create multiple flashcards in a deck in a single transaction",
            annotations = @Tool.Annotations(title = "Create Cards", destructiveHint = false, openWorldHint = false))
    CreateCardsResponse createCards(@ToolArg(description = "ID of the deck")
                                    @Positive final long deckId,
                                    @ToolArg(description = "Cards to create, each with front and back content")
                                    @NotEmpty @Size(max = 100) final List<@Valid NewCard> cards) {
        return createCardsTool.execute(securityService.getUserId(), deckId, cards);
    }

    @Tool(description = "List all flashcards in a deck", annotations = @Tool.Annotations(title = "List Cards",
            readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    ListCardsResponse listCards(@ToolArg(description = "ID of the deck")
                                @Positive final long deckId) {
        return listCardsTool.execute(securityService.getUserId(), deckId);
    }

    @Tool(description = "Search flashcards by text in front or back",
            annotations = @Tool.Annotations(title = "Search Cards", readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    SearchCardsResponse searchCards(@ToolArg(description = "Search query")
                                    @NotBlank @Size(max = 255) final String query,
                                    @ToolArg(description = "ID of the deck to limit search to", required = false)
                                    @Positive final Long deckId) {
        return searchCardsTool.execute(securityService.getUserId(), query, deckId);
    }

    @Tool(description = "Delete one or more flashcards by ID in a single transaction",
            annotations = @Tool.Annotations(title = "Delete Cards", idempotentHint = true, openWorldHint = false))
    DeleteCardsResponse deleteCards(@ToolArg(description = "IDs of the cards to delete")
                                    @NotEmpty @Size(max = 100) final List<@Positive Long> cardIds) {
        return deleteCardsTool.execute(securityService.getUserId(), cardIds);
    }
}
