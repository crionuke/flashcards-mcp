package sh.byv.flashcards.mcp.mcp.deck.tool;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.mcp.deck.tool.createdeck.CreateDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.tool.createdeck.CreateDeckResponse;
import sh.byv.flashcards.mcp.mcp.deck.tool.deletedeck.DeleteDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.tool.deletedeck.DeleteDeckResponse;
import sh.byv.flashcards.mcp.mcp.deck.tool.getdeck.GetDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.tool.getdeck.GetDeckResponse;
import sh.byv.flashcards.mcp.mcp.deck.tool.listdecks.ListDecksTool;
import sh.byv.flashcards.mcp.mcp.deck.tool.listdecks.ListDecksResponse;
import sh.byv.flashcards.mcp.mcp.deck.tool.updatedeck.UpdateDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.tool.updatedeck.UpdateDeckResponse;
import sh.byv.flashcards.mcp.mdc.WithMdcId;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.WrapBusinessError;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WithMdcId
@WrapBusinessError
@AllArgsConstructor
public class DeckTools {

    private final SecurityService securityService;
    private final UpdateDeckTool updateDeckTool;
    private final DeleteDeckTool deleteDeckTool;
    private final CreateDeckTool createDeckTool;
    private final ListDecksTool listDecksTool;
    private final GetDeckTool getDeckTool;

    @Tool(description = "Create a new flashcard deck",
            annotations = @Tool.Annotations(title = "Create Deck", destructiveHint = false,
                    openWorldHint = false))
    CreateDeckResponse createDeck(@ToolArg(description = "Name of the deck")
                                  @NotBlank @Size(max = 255) final String name) {
        return createDeckTool.execute(securityService.getUserId(), name);
    }

    @Tool(description = "List all flashcard decks",
            annotations = @Tool.Annotations(title = "List Decks", readOnlyHint = true,
                    destructiveHint = false, idempotentHint = true, openWorldHint = false))
    ListDecksResponse listDecks() {
        return listDecksTool.execute(securityService.getUserId());
    }

    @Tool(description = "Get a flashcard deck by ID",
            annotations = @Tool.Annotations(title = "Get Deck", readOnlyHint = true,
                    destructiveHint = false, idempotentHint = true, openWorldHint = false))
    GetDeckResponse getDeck(@ToolArg(description = "ID of the deck")
                            @Positive final long deckId) {
        return getDeckTool.execute(securityService.getUserId(), deckId);
    }

    @Tool(description = "Rename a flashcard deck",
            annotations = @Tool.Annotations(title = "Update Deck", destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    UpdateDeckResponse updateDeck(@ToolArg(description = "ID of the deck")
                                  @Positive final long deckId,
                                  @ToolArg(description = "New name for the deck")
                                  @NotBlank @Size(max = 255) final String name) {
        return updateDeckTool.execute(securityService.getUserId(), deckId, name);
    }

    @Tool(description = "Delete a flashcard deck and all its cards",
            annotations = @Tool.Annotations(title = "Delete Deck", idempotentHint = true,
                    openWorldHint = false))
    DeleteDeckResponse deleteDeck(@ToolArg(description = "ID of the deck")
                                  @Positive final long deckId) {
        return deleteDeckTool.execute(securityService.getUserId(), deckId);
    }
}
