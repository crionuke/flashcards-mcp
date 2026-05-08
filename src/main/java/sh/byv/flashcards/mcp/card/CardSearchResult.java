package sh.byv.flashcards.mcp.card;

import java.util.List;

public record CardSearchResult(List<CardEntity> cards, boolean truncated) {
}
