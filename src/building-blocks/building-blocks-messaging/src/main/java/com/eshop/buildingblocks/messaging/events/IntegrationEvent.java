package com.eshop.buildingblocks.messaging.events;

import java.time.Instant;
import java.util.UUID;

public abstract class IntegrationEvent {
    private final UUID id = UUID.randomUUID();
    private final Instant occurredOn = Instant.now();

    public UUID getId() {
        return id;
    }

    public Instant getOccurredOn() {
        return occurredOn;
    }

    public String getEventType() {
        return getClass().getName();
    }
}
