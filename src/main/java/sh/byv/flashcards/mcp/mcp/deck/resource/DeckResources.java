package sh.byv.flashcards.mcp.mcp.deck.resource;

import sh.byv.flashcards.mcp.exception.NotFoundException;
import sh.byv.flashcards.mcp.mcp.deck.resource.deck.DeckContent;
import sh.byv.flashcards.mcp.mcp.deck.resource.deck.DeckResource;
import sh.byv.flashcards.mcp.mdc.WithMdcId;
import sh.byv.flashcards.mcp.security.SecurityService;
import io.quarkiverse.mcp.server.JsonRpcErrorCodes;
import io.quarkiverse.mcp.server.McpException;
import io.quarkiverse.mcp.server.ResourceTemplate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@WithMdcId
@AllArgsConstructor
public class DeckResources {

    private final SecurityService securityService;
    private final DeckResource deckResource;

    @ResourceTemplate(uriTemplate = "file://decks/{id}",
            description = "A flashcard deck by ID")
    DeckContent deck(final String id) {
        final long deckId;
        try {
            deckId = Long.parseLong(id);
        } catch (final NumberFormatException e) {
            throw new McpException("Invalid deck id: " + id, JsonRpcErrorCodes.INVALID_PARAMS);
        }

        try {
            return deckResource.execute(securityService.getUserId(), deckId);
        } catch (final NotFoundException e) {
            throw new McpException(e.getMessage(), JsonRpcErrorCodes.RESOURCE_NOT_FOUND);
        }
    }
}
