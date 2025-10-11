package ru.semavin.financebot.models.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CALLBACK {
    CATEGORY("CHOOSE_"),
    BACK_TO_CATEGORY("BACK_TO_CATEGORY");

    private final String value;
}
