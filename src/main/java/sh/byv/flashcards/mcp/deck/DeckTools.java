package sh.byv.flashcards.mcp.mcp.deck;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.mcp.deck.createdeck.CreateDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.createdeck.CreateDeckResponse;
import sh.byv.flashcards.mcp.mcp.deck.deletedeck.DeleteDeckTool;
import sh.byv.flashcards.mcp.mcp.deck.deletedeck.DeleteDeckResponse;
import sh.byv.flashcards.mcp.mcp.deck.listdecks.ListDecksTool;
import sh.byv.flashcards.mcp.mcp.deck.listdecks.ListDecksResponse;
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
    private final DeleteDeckTool deleteDeckTool;
    private final CreateDeckTool createDeckTool;
    private final ListDecksTool listDecksTool;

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

    @Tool(description = "Delete a flashcard deck and all its cards",
            annotations = @Tool.Annotations(title = "Delete Deck", idempotentHint = true,
                    openWorldHint = false))
    DeleteDeckResponse deleteDeck(@ToolArg(description = "ID of the deck")
                                  @Positive final long deckId) {
        return deleteDeckTool.execute(securityService.getUserId(), deckId);
    }
}
