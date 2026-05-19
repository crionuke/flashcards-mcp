package sh.byv.flashcards.mcp.analytics;

import java.util.Locale;

public enum AnalyticsEventType {

    SSO_COMPLETED,
    CONNECTOR_CONNECTED,
    FIRST_REVIEW_COMPLETED;

    public String getEventType() {
        return name().toLowerCase(Locale.ROOT);
    }
}
