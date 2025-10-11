package ru.semavin.financebot.service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.semavin.financebot.models.entities.Tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TagRepository {
    private final JdbcTemplate jdbc;

    public Tag create(UUID groupId, String slug, UUID categoryId) {
        return jdbc.queryForObject("""
                INSERT INTO tag(group_id, slug, category_id)
                VALUES(?, ?, ?)
                RETURNING id, group_id AS groupId, slug, category_id AS categoryId, created_at AS createdAt
                """, new DataClassRowMapper<>(Tag.class), groupId, slug, categoryId);
    }

    public Optional<Tag> findBySlug(UUID groupId, String slug) {
        var list = jdbc.query("""
                SELECT id, group_id AS groupId, slug, category_id AS categoryId, created_at AS createdAt
                FROM tag WHERE group_id=? AND slug=?
                """, new DataClassRowMapper<>(Tag.class), groupId, slug);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Tag> findByCategory(UUID groupId, UUID categoryId) {
        return jdbc.query("""
                SELECT id, group_id as groupId, slug, category_id AS categoryId, created_at AS createdAt
                FROM tag where group_id=? AND category_id=?
                """, new DataClassRowMapper<>(Tag.class), groupId, categoryId);
    }
}
