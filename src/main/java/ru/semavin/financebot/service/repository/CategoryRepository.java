package ru.semavin.financebot.service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.semavin.financebot.models.entities.Category;
import ru.semavin.financebot.models.enums.CategoryType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CategoryRepository {
    private final JdbcTemplate jdbc;

    public Category create(UUID groupId, String name, CategoryType type) {
        return jdbc.queryForObject("""
                INSERT INTO category(group_id, name, type)
                VALUES(?, ?, ?::category_type)
                RETURNING id, group_id AS groupId, name, type as categoryType, parent_id AS parentId, created_at AS createdAt
                """, new DataClassRowMapper<>(Category.class), groupId, name, type.name());
    }

    public Optional<Category> findByName(UUID groupId, String name, CategoryType type) {
        var list = jdbc.query("""
                SELECT id, group_id AS groupId, name, type as categoryType, parent_id AS parentId, created_at AS createdAt
                FROM category WHERE group_id=? AND name=? AND type=?::category_type
                """, new DataClassRowMapper<>(Category.class), groupId, name, type.name());
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    /**
     * Ищем категорию без указания типа (сначала расход, затем доход).
     */
    public Optional<Category> findByNameAnyType(UUID groupId, String name) {
        var list = jdbc.query("""
                SELECT id, group_id AS groupId, name, type as categoryType, parent_id AS parentId, created_at AS createdAt
                FROM category WHERE group_id=? AND name=? ORDER BY type
                """, new DataClassRowMapper<>(Category.class), groupId, name);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Category> findById(UUID id) {
        var list = jdbc.query("""
                SELECT id, group_id AS groupId, name, type as categoryType, parent_id AS parentId, created_at AS createdAt
                FROM category WHERE id=?
                """, new DataClassRowMapper<>(Category.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Category> findAll(UUID groupId) {
        return jdbc.query("""
                SELECT id, group_id AS groupId, name, type as categoryType, parent_id AS parentId, created_at AS createdAt
                from category where group_id=?;
                """, new DataClassRowMapper<>(Category.class), groupId);
    }

}
