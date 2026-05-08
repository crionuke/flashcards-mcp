package sh.byv.flashcards.mcp.card;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum CardState {

    NEW(1),
    LEARNING(2),
    REVIEW(3),
    RELEARNING(4);

    private final int id;

    CardState(final int id) {
        this.id = id;
    }

    public static CardState fromId(final int id) {
        return Arrays.stream(values())
                .filter(state -> state.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown CardState id: " + id));
    }

    @Converter(autoApply = true)
    public static class CardStateConverter implements AttributeConverter<CardState, Integer> {

        @Override
        public Integer convertToDatabaseColumn(final CardState state) {
            return state == null ? null : state.getId();
        }

        @Override
        public CardState convertToEntityAttribute(final Integer id) {
            return id == null ? null : CardState.fromId(id);
        }
    }
}
