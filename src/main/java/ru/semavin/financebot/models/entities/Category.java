package ru.semavin.financebot.models.entities;

import ru.semavin.financebot.models.enums.CategoryType;

import java.util.UUID;

public record Category(
        UUID id,
        UUID groupId,
        String name,
        CategoryType categoryType
) {
}
