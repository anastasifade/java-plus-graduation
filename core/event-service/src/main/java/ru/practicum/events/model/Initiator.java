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
public class Initiator {

    @Column(name = "initiator_id", nullable = false)
    private Long initiatorId;

    @Column(name = "initiator_name", nullable = false)
    private String initiatorName;
}
