package ru.semavin.financebot.models.entities;

import java.time.Instant;
import java.util.UUID;

public record GroupMember(
        UUID id,
        UUID groupId,
        Instant createdAt
) {
}
