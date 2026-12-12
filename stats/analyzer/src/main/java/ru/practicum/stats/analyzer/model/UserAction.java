package ru.practicum.stats.analyzer.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "user_actions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long user;

    @Column(name = "event_id", nullable = false)
    private Long event;

    @Column(nullable = false)
    private Double score;

    @Column(nullable = false)
    private Instant timestamp;

    public boolean isAfter(Instant other) {
        return timestamp.isAfter(other);
    }

    public boolean hasScoreGreaterThanOrEqualTo(Double other) {
        return score >= other;
    }
}
