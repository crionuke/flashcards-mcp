package sh.byv.flashcards.mcp.waitlist;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
class WaitlistRepository implements PanacheRepository<WaitlistEntity> {
    Optional<WaitlistEntity> findByTypeAndEmail(String type, String email) {
        return find("type = ?1 and email = ?2", type, email).firstResultOptional();
    }
}