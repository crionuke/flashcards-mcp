package sh.byv.flashcards.mcp.fsrs;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

import java.time.Duration;
import java.util.List;

@ConfigMapping(prefix = "flashcards.fsrs")
public interface FsrsConfig {

    @WithDefault("0.9")
    double desiredRetention();

    @WithDefault("1m,10m")
    List<Duration> learningSteps();

    @WithDefault("10m")
    List<Duration> relearningSteps();

    @WithDefault("0.4")
    double initialStabilityAgain();

    @WithDefault("2.4")
    double initialStabilityGood();

    @WithDefault("5.8")
    double initialStabilityEasy();

    @WithDefault("0.3")
    double initialDifficulty();
}
