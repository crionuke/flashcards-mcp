package sh.byv.flashcards.waitlist;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@ApplicationScoped
@AllArgsConstructor
class WaitlistService {

    private final WaitlistRepository waitlistRepository;

    @Transactional
    void register(final String email) {
        if (waitlistRepository.findByEmail(email).isEmpty()) {
            final var entity = new WaitlistEntity();
            entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
            entity.setEmail(email);
            waitlistRepository.persist(entity);
            log.info("Registered waitlist entry: {}", email);
        }
    }
}