package vn.edu.sporthub.court;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "courts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Court {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal hourlyPrice;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    public Court(String name, String imageUrl, BigDecimal price, Instant now) {
        update(name, imageUrl, price, true);
        this.createdAt = now;
    }

    public void update(String name, String imageUrl, BigDecimal price, boolean active) {
        this.name = name.trim();
        this.imageUrl = imageUrl;
        this.hourlyPrice = price;
        this.active = active;
    }
}
