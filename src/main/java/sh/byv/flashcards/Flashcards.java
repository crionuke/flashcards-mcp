package sh.byv.flashcards;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class Flashcards {

    static void main(final String... args) {
        Quarkus.run(args);
    }
}
