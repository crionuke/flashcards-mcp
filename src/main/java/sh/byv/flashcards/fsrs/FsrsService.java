package sh.byv.flashcards.mcp.fsrs;

import sh.byv.flashcards.mcp.card.CardEntity;
import sh.byv.flashcards.mcp.card.CardState;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
public class FsrsService {

    private static final double DECAY = -0.5;
    private static final double FACTOR = Math.pow(0.9, 1.0 / DECAY) - 1.0;

    private final FsrsConfig config;

    public void apply(final CardEntity card, final Rating rating) {
        final var now = OffsetDateTime.now(ZoneOffset.UTC);

        switch (card.getState()) {
            case NEW -> applyNew(card, rating, now);
            case LEARNING, RELEARNING -> applyLearning(card, rating, now);
            case REVIEW -> applyReview(card, rating, now);
        }
    }

    private void applyNew(final CardEntity card, final Rating rating, final OffsetDateTime now) {
        final var stability = initialStability(rating);
        final var difficulty = clampDifficulty(config.initialDifficulty() + difficultyDelta(rating));

        card.setStability(stability);
        card.setDifficulty(difficulty);

        switch (rating) {
            case AGAIN -> {
                card.setState(CardState.LEARNING);
                card.setStepIndex(0);
                card.setDueDate(now.plus(config.learningSteps().getFirst()));
            }
            case GOOD -> {
                if (config.learningSteps().size() > 1) {
                    card.setState(CardState.LEARNING);
                    card.setStepIndex(1);
                    card.setDueDate(now.plus(config.learningSteps().get(1)));
                } else {
                    card.setState(CardState.REVIEW);
                    card.setStepIndex(0);
                    card.setDueDate(now.plus(nextInterval(stability)));
                }
            }
            case EASY -> {
                card.setState(CardState.REVIEW);
                card.setStepIndex(0);
                card.setDueDate(now.plus(nextInterval(stability)));
            }
        }
    }

    private void applyLearning(final CardEntity card, final Rating rating, final OffsetDateTime now) {
        final var isLearning = card.getState() == CardState.LEARNING;
        final var steps = isLearning ? config.learningSteps() : config.relearningSteps();

        switch (rating) {
            case AGAIN -> {
                card.setStepIndex(0);
                card.setDueDate(now.plus(steps.getFirst()));
                if (!isLearning) {
                    card.setLapses(card.getLapses() + 1);
                }
            }
            case GOOD -> {
                final var nextStep = card.getStepIndex() + 1;
                if (nextStep < steps.size()) {
                    card.setStepIndex(nextStep);
                    card.setDueDate(now.plus(steps.get(nextStep)));
                } else {
                    graduate(card, now);
                }
            }
            case EASY -> graduate(card, now);
        }

        card.setDifficulty(clampDifficulty(card.getDifficulty() + difficultyDelta(rating)));
        if (card.getState() == CardState.REVIEW) {
            card.setStability(nextStability(card.getStability(), card.getDifficulty(), rating));
        }
    }

    private void applyReview(final CardEntity card, final Rating rating, final OffsetDateTime now) {
        final var newStability = nextStability(card.getStability(), card.getDifficulty(), rating);
        final var newDifficulty = clampDifficulty(card.getDifficulty() + difficultyDelta(rating));

        card.setStability(newStability);
        card.setDifficulty(newDifficulty);

        switch (rating) {
            case AGAIN -> {
                card.setState(CardState.RELEARNING);
                card.setStepIndex(0);
                card.setLapses(card.getLapses() + 1);
                card.setDueDate(now.plus(config.relearningSteps().getFirst()));
            }
            case GOOD -> card.setDueDate(now.plus(nextInterval(newStability)));
            case EASY -> card.setDueDate(now.plus(nextInterval(newStability).multipliedBy(130).dividedBy(100)));
        }
    }

    private void graduate(final CardEntity card, final OffsetDateTime now) {
        card.setState(CardState.REVIEW);
        card.setStepIndex(0);
        final var stability = card.getStability() > 0 ? card.getStability() : initialStability(Rating.GOOD);
        card.setStability(stability);
        card.setDueDate(now.plus(nextInterval(stability)));
    }

    double initialStability(final Rating rating) {
        return switch (rating) {
            case AGAIN -> config.initialStabilityAgain();
            case GOOD -> config.initialStabilityGood();
            case EASY -> config.initialStabilityEasy();
        };
    }

    double nextStability(final double stability, final double difficulty, final Rating rating) {
        if (rating == Rating.AGAIN) {
            return Math.max(0.1, stability * 0.5 * (1.0 - difficulty));
        }
        final var ratingBonus = switch (rating) {
            case GOOD -> 1.0;
            case EASY -> 1.3;
            default -> 1.0;
        };
        final var retrievability = Math.pow(1.0 + FACTOR * elapsedDays(stability), DECAY);
        return stability * (1.0 + Math.exp(5.0 - 5.0 * difficulty)
                * Math.pow(stability, -0.2)
                * (Math.exp((1.0 - retrievability) * ratingBonus) - 1.0));
    }

    Duration nextInterval(final double stability) {
        final var desiredRetention = config.desiredRetention();
        final var intervalDays = stability / FACTOR * (Math.pow(desiredRetention, 1.0 / DECAY) - 1.0);
        final var clampedDays = Math.max(1.0, Math.min(intervalDays, 365.0));
        return Duration.ofMinutes(Math.round(clampedDays * 24 * 60));
    }

    private double elapsedDays(final double stability) {
        return stability > 0 ? stability : 1.0;
    }

    private double difficultyDelta(final Rating rating) {
        return switch (rating) {
            case AGAIN -> 0.1;
            case GOOD -> 0.0;
            case EASY -> -0.1;
        };
    }

    private double clampDifficulty(final double difficulty) {
        return Math.max(0.0, Math.min(1.0, difficulty));
    }
}
