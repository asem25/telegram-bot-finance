package ru.semavin.financebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.entities.CategoryWithTags;
import ru.semavin.financebot.models.enums.CategoryType;
import ru.semavin.financebot.service.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categories;
    private final TagService tagService;

    @Transactional
    public Category createOrGet(UUID groupId, String name, CategoryType type) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) throw new IllegalArgumentException("Пустое имя категории");
        return categories.findByName(groupId, n, type).orElseGet(() -> categories.create(groupId, n, type));
    }

    public Optional<Category> findAny(UUID groupId, String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) return Optional.empty();
        return categories.findByNameAnyType(groupId, n);
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(UUID id) {
        return categories.findById(id);
    }

    @Transactional(readOnly = true)
    public CategoryWithTags findByNameWithTagWithoutRubles(UUID groupId, UUID idCategory) {
        Optional<Category> category = findById(idCategory);
        if (category.isPresent()) {
            var listTags = tagService.findByAllByCategory
                    (groupId, category.get().id());
            return CategoryWithTags.builder()
                    .category(category.get())
                    .tags(listTags)
                    .build();
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll(UUID groupId) {
        return categories.findAll(groupId);
    }

}
