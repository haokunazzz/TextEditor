package lab1.core;

import java.time.Instant;

public abstract class DomainEvent {
    private final Instant occurredAt = Instant.now();

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String type() {
        return getClass().getSimpleName();
    }
}
