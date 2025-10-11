package ru.semavin.financebot.models.entities;

import ru.semavin.financebot.models.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Хранит все возможные операции
 * @param id
 * @param groupId
 * @param userId
 * @param type
 * @param categoryId
 * @param tagSlug
 * @param amountOriginal
 * @param occurredAt
 * @param description
 * @param createdAt
 */
public record BookOperations(
        UUID id,
                             UUID groupId,
                             UUID userId,

                             TransactionType type,       // EXPENSE | INCOME
                             UUID categoryId,      // обязателен
                             String tagSlug,       // по какому тегу пришло

                             BigDecimal amountOriginal, // ISO, напр. "RUB"

                             Instant occurredAt,
                             String description,
                             Instant createdAt) {
}
