package ru.semavin.financebot.models.entities;

import java.time.Instant;
import java.util.UUID;

public record Tag(
        UUID id,
        UUID groupId,
        String slug, //еда кофе пицца кофейня
        UUID categoryId,
        Instant createdAt
) {
}
