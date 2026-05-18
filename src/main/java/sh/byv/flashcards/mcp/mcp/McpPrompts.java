package sh.byv.flashcards.mcp.mcp;

import io.quarkiverse.mcp.server.Prompt;
import io.quarkiverse.mcp.server.PromptMessage;

public class McpPrompts {

    @Prompt(name = "recall", title = "Generative Recall Session",
            description = "Run a generative spaced-recall session over the user's flashcards")
    PromptMessage recall() {
        return PromptMessage.withUserRole("""
                Run a generative spaced-recall study session over the user's flashcards.
                
                Available tools:
                - listDecks — show the user's decks.
                - getNextCard(deckId) — fetch the next card due for review in a deck.
                - reviewCard(cardId, rating) — submit a rating after the user's recall attempt. Rating values:
                    AGAIN — does not match the expected answer.
                    GOOD — partially matches the expected answer.
                    EASY — fully matches the expected answer.
                - createDeck, deleteDeck, listCards, createCards, deleteCards — manage decks and cards on request.
                
                Session flow:
                1. Call listDecks and ask the user which deck to study, unless they already named one.
                2. Loop:
                   a. Call getNextCard for the chosen deck. If no card is returned, the session is done.
                   b. Show the card front and ask the user to recall the answer. Do not reveal the back.
                   c. After the user answers, reveal the back and judge their recall against it.
                   d. Call reviewCard with the chosen rating, then continue with the card returned in the response.
                3. If the user asks to add, edit, or remove decks or cards during the session, use the management tools above and resume the loop.
                """);
    }
}
