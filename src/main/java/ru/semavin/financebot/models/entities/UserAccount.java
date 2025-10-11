package ru.semavin.financebot.models.entities;

import java.time.Instant;
import java.util.UUID;

public record UserAccount(
        UUID id,
        Long tgUserId,
        String username,
        Instant createdAt
) { }
