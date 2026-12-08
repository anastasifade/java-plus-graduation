package ru.practicum.events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Location {

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lon;
}
