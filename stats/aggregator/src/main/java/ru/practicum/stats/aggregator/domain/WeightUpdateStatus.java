package ru.practicum.stats.aggregator.domain;

public record WeightUpdateStatus(
        double oldWeight,
        double newWeight,
        double delta
) {
    public boolean wasUpdated() {
        return delta != 0.0;
    }
}
