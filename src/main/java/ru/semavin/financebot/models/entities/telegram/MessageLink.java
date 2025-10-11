package ru.semavin.financebot.models.entities.telegram;

import java.time.Instant;
import java.util.UUID;

public record MessageLink(
        UUID id,
        UUID ledgerEntryId,
        Long chatId,
        Integer messageId,
        Instant createdAt
) {
}
