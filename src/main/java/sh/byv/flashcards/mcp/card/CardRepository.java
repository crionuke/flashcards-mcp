package sh.byv.flashcards.mcp.card;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@ApplicationScoped
class CardRepository implements PanacheRepository<CardEntity> {

    List<CardEntity> findByDeckIdAndUserId(final String userId, final Long deckId) {
        return list("deck.userId = ?1 and deck.id = ?2", userId, deckId);
    }

    Optional<CardEntity> findByIdAndUserId(final String userId, final Long id) {
        return find("deck.userId = ?1 and id = ?2", userId, id).firstResultOptional();
    }

    Optional<CardEntity> findNextDue(final String userId, final Long deckId, final OffsetDateTime now) {
        return find("deck.userId = ?1 and deck.id = ?2 and dueDate <= ?3 order by dueDate asc",
                userId, deckId, now).firstResultOptional();
    }

    long countDue(final String userId, final Long deckId, final OffsetDateTime now) {
        return count("deck.userId = ?1 and deck.id = ?2 and dueDate <= ?3", userId, deckId, now);
    }

    List<CardEntity> search(final String userId, final Long deckId, final List<String> tokens, final int limit) {
        final var params = new HashMap<String, Object>();
        params.put("userId", userId);

        final var hql = new StringBuilder("from CardEntity c join fetch c.deck d where d.userId = :userId");
        if (deckId != null) {
            hql.append(" and d.id = :deckId");
            params.put("deckId", deckId);
        }
        for (var i = 0; i < tokens.size(); i++) {
            final var key = "tok" + i;
            hql.append(" and (lower(c.front) like :").append(key)
                    .append(" escape '\\\\' or lower(c.back) like :").append(key)
                    .append(" escape '\\\\')");
            params.put(key, "%" + escapeForLike(tokens.get(i).toLowerCase(Locale.ROOT)) + "%");
        }
        hql.append(" order by c.createdAt desc, c.id desc");
        return find(hql.toString(), params).range(0, limit - 1).list();
    }

    private static String escapeForLike(final String input) {
        return input.replace("\\\\", "\\\\\\\\")
                .replace("%", "\\\\%")
                .replace("_", "\\\\_");
    }
}
