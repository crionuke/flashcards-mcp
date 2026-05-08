package sh.byv.flashcards.mcp;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class FlashcardsApplication {

    static void main(final String... args) {
        Quarkus.run(args);
    }
}
