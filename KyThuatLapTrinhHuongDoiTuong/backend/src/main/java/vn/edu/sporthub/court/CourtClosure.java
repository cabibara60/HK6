package vn.edu.sporthub.court;

import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "court_closures")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CourtClosure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long courtId;

    @Column(nullable = false)
    private Instant startsAt;

    @Column(nullable = false)
    private Instant endsAt;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(nullable = false)
    private Long createdBy;

    @Column(nullable = false)
    private Instant createdAt;

    public CourtClosure(
            Long courtId, Instant start, Instant end, String reason, Long actor, Instant now) {
        this.courtId = courtId;
        this.startsAt = start;
        this.endsAt = end;
        this.reason = reason.trim();
        this.createdBy = actor;
        this.createdAt = now;
    }
}
