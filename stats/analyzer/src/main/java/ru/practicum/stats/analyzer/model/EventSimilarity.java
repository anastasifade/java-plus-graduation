package ru.practicum.stats.analyzer.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "similarity")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class EventSimilarity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event1_id", nullable = false)
    private Long firstEvent;

    @Column(name = "event2_id", nullable = false)
    private Long secondEvent;

    @Column(name = "similarity_score", nullable = false)
    private Double score;

    @Column(nullable = false)
    private Instant timestamp;

    public boolean isAfter(Instant other) {
        return timestamp.isAfter(other);
    }

}
