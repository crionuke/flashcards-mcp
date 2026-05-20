package sh.byv.flashcards.mcp.deck;

import io.quarkus.hibernate.orm.panache.common.ProjectedFieldName;

public record DeckCardCount(@ProjectedFieldName("d.id") Long deckId,
                            @ProjectedFieldName("count(c)") Long cardCount,
                            @ProjectedFieldName("count(case when c.dueDate <= :now then 1 end)") Long dueCards) {
}
