package ru.semavin.financebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.entities.Tag;
import ru.semavin.financebot.service.repository.CategoryRepository;
import ru.semavin.financebot.service.repository.TagRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tags;
    private final CategoryRepository categories;

    @Transactional
    public Tag create(UUID groupId, String slugRaw, String categoryName) {
        String slug = Parser.normalizeSlug(slugRaw);
        if (!Parser.isValidSlug(slug))
            throw new IllegalArgumentException("Неверный формат тега: буквы/цифры/_/-, 1..32");
        Category cat = categories.findByNameAnyType(groupId, categoryName.trim())
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + categoryName));
        return tags.create(groupId, slug, cat.id());
    }

    public List<Tag> findByAllByCategory(UUID groupId, UUID categoryId) {
        return tags.findByCategory(groupId, categoryId);
    }
}
