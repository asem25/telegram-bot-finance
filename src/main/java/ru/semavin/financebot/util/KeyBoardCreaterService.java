package ru.semavin.financebot.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.enums.CALLBACK;
import ru.semavin.financebot.service.CategoryService;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class KeyBoardCreaterService {
    private final CategoryService categoryService;

    public InlineKeyboardMarkup createWithCategories(UUID groupId) {
        InlineKeyboardRow rows = new InlineKeyboardRow();

        for (Category category : categoryService.findAll(groupId)) {
            UUID uuid = category.id();
            String callbackData = CALLBACK.CATEGORY.getValue() + uuid;

            InlineKeyboardButton btn = InlineKeyboardButton.builder()
                    .text(category.name())
                    .callbackData(callbackData)
                    .build();

            rows.add(btn);
        }

        return InlineKeyboardMarkup.builder().keyboard(List.of(rows)).build();
    }

    public InlineKeyboardMarkup backToCategories() {
        InlineKeyboardRow rows = new InlineKeyboardRow();

        InlineKeyboardButton btn = InlineKeyboardButton.builder()
                .text("Назад к категориям")
                .callbackData("BACK_TO_CATEGORY")
                .build();

        rows.add(btn);

        return InlineKeyboardMarkup.builder().keyboard(List.of(rows)).build();
    }
}
