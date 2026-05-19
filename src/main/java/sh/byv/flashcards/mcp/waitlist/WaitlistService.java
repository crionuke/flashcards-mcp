package sh.byv.flashcards.mcp.waitlist;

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
    void register(String type, String email) {
        if (waitlistRepository.findByTypeAndEmail(type, email).isEmpty()) {
            WaitlistEntity entity = new WaitlistEntity();
            entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
            entity.setType(type);
            entity.setEmail(email);
            entity.setProcessed(false);
            waitlistRepository.persist(entity);
            log.info("Registered waitlist entry: {}/{}", type, email);
        }
    }
}