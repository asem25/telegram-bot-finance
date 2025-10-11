package ru.semavin.financebot.models.entities;

import java.time.Instant;
import java.util.UUID;

public record Group(
        UUID id,
        String name,
        UUID ownerId,
        Instant createdAt
) {
}
