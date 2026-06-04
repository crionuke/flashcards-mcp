package sh.byv.flashcards.mcp.seed;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.card.CardService;
import sh.byv.flashcards.mcp.deck.DeckService;
import sh.byv.flashcards.mcp.mcp.card.createcards.NewCard;

import java.util.List;
import java.util.Map;

@Slf4j
@Transactional
@ApplicationScoped
@AllArgsConstructor
public class SeedService {

    private static final List<SampleDeck> SAMPLE_DECKS = List.of(
            new SampleDeck("World capitals", List.of(
                    Map.entry("France", "Paris"),
                    Map.entry("Germany", "Berlin"),
                    Map.entry("Italy", "Rome"),
                    Map.entry("Spain", "Madrid"),
                    Map.entry("Japan", "Tokyo"),
                    Map.entry("China", "Beijing"),
                    Map.entry("India", "New Delhi"),
                    Map.entry("Brazil", "Brasília"),
                    Map.entry("Australia", "Canberra"),
                    Map.entry("Canada", "Ottawa"),
                    Map.entry("Mexico", "Mexico City"),
                    Map.entry("Russia", "Moscow"),
                    Map.entry("South Korea", "Seoul"),
                    Map.entry("Egypt", "Cairo"),
                    Map.entry("Argentina", "Buenos Aires"),
                    Map.entry("Turkey", "Ankara"),
                    Map.entry("Thailand", "Bangkok"),
                    Map.entry("Norway", "Oslo"),
                    Map.entry("Greece", "Athens"),
                    Map.entry("Portugal", "Lisbon"))),
            new SampleDeck("English words", List.of(
                    Map.entry("Ephemeral", "Lasting for a very short time"),
                    Map.entry("Ubiquitous", "Present everywhere"),
                    Map.entry("Serendipity", "A pleasant surprise found by chance"),
                    Map.entry("Quintessential", "Representing the most perfect example"),
                    Map.entry("Eloquent", "Fluent and persuasive in speech"),
                    Map.entry("Ambiguous", "Open to more than one interpretation"),
                    Map.entry("Pragmatic", "Dealing with things sensibly and realistically"),
                    Map.entry("Resilient", "Able to recover quickly from difficulties"),
                    Map.entry("Meticulous", "Showing great attention to detail"),
                    Map.entry("Tenacious", "Holding firmly; persistent"))));

    private final SeedConfig config;
    private final DeckService deckService;
    private final CardService cardService;

    public boolean shouldSeed(final String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return config.emails().stream()
                .filter(configured -> !configured.isBlank())
                .anyMatch(configured -> configured.equalsIgnoreCase(email));
    }

    public void populate(final String userId) {
        if (!deckService.findAllByUserId(userId).isEmpty()) {
            log.info("Skipping seed, user already has decks: {}", userId);
            return;
        }
        SAMPLE_DECKS.forEach(sample -> {
            final var deck = deckService.create(userId, sample.name());
            final var cards = sample.cards().stream()
                    .map(entry -> new NewCard(entry.getKey(), entry.getValue()))
                    .toList();
            cardService.createMany(userId, deck.getId(), cards);
            log.info("Seeded deck {} with {} cards for user: {}",
                    deck.getId(), cards.size(), userId);
        });
    }

    private record SampleDeck(String name, List<Map.Entry<String, String>> cards) {
    }
}
