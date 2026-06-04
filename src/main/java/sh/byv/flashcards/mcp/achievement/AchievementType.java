package sh.byv.flashcards.mcp.achievement;

import java.util.Locale;

public enum AchievementType {

    CONNECTOR_CONNECTED,
    FIRST_DECK_CREATED,
    FIRST_REVIEW_COMPLETED;

    public String getEventName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
