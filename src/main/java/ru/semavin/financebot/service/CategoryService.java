package ru.semavin.financebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.enums.CategoryType;
import ru.semavin.financebot.service.repository.CategoryRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categories;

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
}
