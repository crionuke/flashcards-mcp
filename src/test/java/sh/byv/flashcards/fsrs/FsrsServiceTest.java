package sh.byv.flashcards.mcp.fsrs;

import sh.byv.flashcards.mcp.card.CardEntity;
import sh.byv.flashcards.mcp.card.CardState;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class FsrsServiceTest {

    private static final double DELTA = 1e-9;

    @Inject
    FsrsService fsrsService;

    @Inject
    FsrsConfig config;

    @Test
    void applyNew_again() {
        final var card = newCard();

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.AGAIN);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.LEARNING, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(config.initialStabilityAgain(), card.getStability(), DELTA);
        assertEquals(config.initialDifficulty() + 0.1, card.getDifficulty(), DELTA);
        assertEquals(0, card.getLapses());
        assertDueDateNear(before, after, card.getDueDate(), config.learningSteps().getFirst());
    }

    @Test
    void applyNew_good_advancesToSecondLearningStep() {
        final var card = newCard();

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.GOOD);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.LEARNING, card.getState());
        assertEquals(1, card.getStepIndex());
        assertEquals(config.initialStabilityGood(), card.getStability(), DELTA);
        assertEquals(config.initialDifficulty(), card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(), config.learningSteps().get(1));
    }

    @Test
    void applyNew_easy_graduatesToReview() {
        final var card = newCard();

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.EASY);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(config.initialStabilityEasy(), card.getStability(), DELTA);
        assertEquals(config.initialDifficulty() - 0.1, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(),
                fsrsService.nextInterval(config.initialStabilityEasy()));
    }

    @Test
    void applyLearning_again_resetsToFirstStep() {
        final var card = learningCard(1, 2.4, 0.4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.AGAIN);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.LEARNING, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(0, card.getLapses(), "LEARNING does not bump lapses");
        assertEquals(2.4, card.getStability(), DELTA);
        assertEquals(0.5, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(), config.learningSteps().getFirst());
    }

    @Test
    void applyLearning_good_advancesToNextStep() {
        final var card = learningCard(0, 2.4, 0.4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.GOOD);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.LEARNING, card.getState());
        assertEquals(1, card.getStepIndex());
        assertEquals(2.4, card.getStability(), DELTA);
        assertEquals(0.4, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(), config.learningSteps().get(1));
    }

    @Test
    void applyLearning_good_atLastStep_graduates() {
        final var startStability = 2.4;
        final var card = learningCard(1, startStability, 0.4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.GOOD);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(0.4, card.getDifficulty(), DELTA);
        assertEquals(fsrsService.nextStability(startStability, 0.4, Rating.GOOD),
                card.getStability(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(),
                fsrsService.nextInterval(startStability));
    }

    @Test
    void applyLearning_easy_graduatesImmediately() {
        final var startStability = 2.4;
        final var card = learningCard(0, startStability, 0.4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.EASY);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(0.3, card.getDifficulty(), DELTA);
        assertEquals(fsrsService.nextStability(startStability, 0.3, Rating.EASY),
                card.getStability(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(),
                fsrsService.nextInterval(startStability));
    }

    @Test
    void applyReview_again_dropsToRelearning() {
        final var startStability = 10.0;
        final var startDifficulty = 0.4;
        final var card = reviewCard(startStability, startDifficulty, 2);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.AGAIN);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.RELEARNING, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(3, card.getLapses());
        assertEquals(fsrsService.nextStability(startStability, startDifficulty, Rating.AGAIN),
                card.getStability(), DELTA);
        assertEquals(0.5, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(), config.relearningSteps().getFirst());
    }

    @Test
    void applyReview_good_usesFullInterval() {
        final var startStability = 10.0;
        final var startDifficulty = 0.4;
        final var card = reviewCard(startStability, startDifficulty, 0);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.GOOD);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        final var newStability = fsrsService.nextStability(startStability, startDifficulty, Rating.GOOD);
        assertEquals(newStability, card.getStability(), DELTA);
        assertEquals(0.4, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(), fsrsService.nextInterval(newStability));
    }

    @Test
    void applyReview_easy_uses130PercentInterval() {
        final var startStability = 10.0;
        final var startDifficulty = 0.4;
        final var card = reviewCard(startStability, startDifficulty, 0);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.EASY);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        final var newStability = fsrsService.nextStability(startStability, startDifficulty, Rating.EASY);
        assertEquals(newStability, card.getStability(), DELTA);
        assertEquals(0.3, card.getDifficulty(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(),
                fsrsService.nextInterval(newStability).multipliedBy(130).dividedBy(100));
    }

    @Test
    void applyRelearning_again_bumpsLapses() {
        final var card = relearningCard(0, 1.5, 0.5, 4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.AGAIN);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.RELEARNING, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(5, card.getLapses(), "RELEARNING bumps lapses on AGAIN");
        assertDueDateNear(before, after, card.getDueDate(), config.relearningSteps().getFirst());
    }

    @Test
    void applyRelearning_good_graduatesBackToReview() {
        final var startStability = 1.5;
        final var card = relearningCard(0, startStability, 0.5, 4);

        final var before = OffsetDateTime.now(ZoneOffset.UTC);
        fsrsService.apply(card, Rating.GOOD);
        final var after = OffsetDateTime.now(ZoneOffset.UTC);

        assertEquals(CardState.REVIEW, card.getState());
        assertEquals(0, card.getStepIndex());
        assertEquals(4, card.getLapses(), "GOOD does not bump lapses");
        assertEquals(fsrsService.nextStability(startStability, 0.5, Rating.GOOD),
                card.getStability(), DELTA);
        assertDueDateNear(before, after, card.getDueDate(),
                fsrsService.nextInterval(startStability));
    }

    @Test
    void initialStability_returnsConfiguredValue() {
        assertEquals(config.initialStabilityAgain(), fsrsService.initialStability(Rating.AGAIN), DELTA);
        assertEquals(config.initialStabilityGood(), fsrsService.initialStability(Rating.GOOD), DELTA);
        assertEquals(config.initialStabilityEasy(), fsrsService.initialStability(Rating.EASY), DELTA);
    }

    @Test
    void nextStability_again_appliesFormula() {
        assertEquals(0.6, fsrsService.nextStability(2.0, 0.4, Rating.AGAIN), DELTA);
    }

    @Test
    void nextStability_again_floorsAtTenth() {
        assertEquals(0.1, fsrsService.nextStability(0.01, 0.5, Rating.AGAIN), DELTA);
    }

    @Test
    void nextInterval_clampsToOneDayMinimum() {
        assertEquals(Duration.ofDays(1), fsrsService.nextInterval(0.0));
    }

    @Test
    void nextInterval_clampsTo365DaysMaximum() {
        assertEquals(Duration.ofDays(365), fsrsService.nextInterval(1_000_000.0));
    }

    @Test
    void difficulty_clampsAtOne() {
        final var card = reviewCard(10.0, 0.95, 0);

        fsrsService.apply(card, Rating.AGAIN);

        assertEquals(1.0, card.getDifficulty(), DELTA);
    }

    @Test
    void difficulty_clampsAtZero() {
        final var card = reviewCard(10.0, 0.05, 0);

        fsrsService.apply(card, Rating.EASY);

        assertEquals(0.0, card.getDifficulty(), DELTA);
    }

    private static CardEntity newCard() {
        return new CardEntity(null, "front", "back");
    }

    private static CardEntity learningCard(final int stepIndex, final double stability, final double difficulty) {
        final var card = newCard();
        card.setState(CardState.LEARNING);
        card.setStepIndex(stepIndex);
        card.setStability(stability);
        card.setDifficulty(difficulty);
        return card;
    }

    private static CardEntity reviewCard(final double stability, final double difficulty, final int lapses) {
        final var card = newCard();
        card.setState(CardState.REVIEW);
        card.setStability(stability);
        card.setDifficulty(difficulty);
        card.setLapses(lapses);
        return card;
    }

    private static CardEntity relearningCard(final int stepIndex, final double stability,
                                             final double difficulty, final int lapses) {
        final var card = newCard();
        card.setState(CardState.RELEARNING);
        card.setStepIndex(stepIndex);
        card.setStability(stability);
        card.setDifficulty(difficulty);
        card.setLapses(lapses);
        return card;
    }

    private static void assertDueDateNear(final OffsetDateTime before, final OffsetDateTime after,
                                          final OffsetDateTime actual, final Duration expected) {
        final var lower = before.plus(expected);
        final var upper = after.plus(expected);
        assertFalse(actual.isBefore(lower),
                "dueDate " + actual + " is before lower bound " + lower);
        assertFalse(actual.isAfter(upper),
                "dueDate " + actual + " is after upper bound " + upper);
    }
}
