package ru.semavin.financebot.models.entities.telegram;

import java.time.Instant;
import java.util.UUID;

public record InteractionSession(
        UUID id,
        UUID userId,
        UUID groupId,
        InteractionType type,
        int step,
        String payloadJson,     // временные данные мастера
        Instant createdAt,
        Instant updatedAt
) {
}
