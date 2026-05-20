package sh.byv.flashcards.waitlist;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
class WaitlistRepository implements PanacheRepository<WaitlistEntity> {
    Optional<WaitlistEntity> findByEmail(final String email) {
        return find("email = ?1", email).firstResultOptional();
    }
}