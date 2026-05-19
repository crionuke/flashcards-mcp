package sh.byv.flashcards.mcp.analytics;

import java.util.Locale;

public enum AnalyticsEventType {

    CONNECTOR_CONNECTED,
    FIRST_DECK_CREATED,
    FIRST_REVIEW_COMPLETED;

    public String getEventType() {
        return name().toLowerCase(Locale.ROOT);
    }
}
