package sh.byv.flashcards.mcp.waitlist;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "flashcards_waitlist")
class WaitlistEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private boolean processed;
}