package ru.semavin.financebot.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.enums.CategoryType;
import ru.semavin.financebot.service.repository.BookOperationsRepository;
import ru.semavin.financebot.service.repository.CategoryRepository;
import ru.semavin.financebot.service.repository.TagRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TagPostingService {
    private final TagRepository tags;
    private final CategoryRepository categories;
    private final BookOperationsRepository ledger;


    @Transactional
    public TagReturn addByTag(UUID groupId, UUID userId, String slugRaw,
                                              BigDecimal amount, String desc) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Сумма должна быть > 0");
        String slug = Parser.normalizeSlug(slugRaw);

        var tag = tags.findBySlug(groupId, slug)
                .orElseThrow(() -> new IllegalArgumentException("Неизвестный тег: " + slug));
        Category cat = categories.findById(tag.categoryId())
                .orElseThrow(() -> new IllegalStateException("Категория не найдена для тега: " + slug));

        CategoryType type = cat.categoryType();
        ledger.insert(groupId, userId, type, cat.id(), tag.slug(), amount, LocalDate.now(), desc);

        return new TagReturn(amount, cat);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public class TagReturn {
        private final BigDecimal amount;
        private final Category type;
    }
}
