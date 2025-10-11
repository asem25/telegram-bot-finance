package ru.semavin.financebot.service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.semavin.financebot.models.entities.BookOperations;
import ru.semavin.financebot.models.enums.CategoryType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BookOperationsRepository {

    private final JdbcTemplate jdbc;

    public BookOperations insert(UUID groupId, UUID userId, CategoryType type, UUID categoryId,
                                 String tagSlug, BigDecimal amount, LocalDate occurredAt, String description) {
        return jdbc.queryForObject("""
                        INSERT INTO ledger_entry(group_id, user_id, type, category_id, tag_slug, amount, occurred_at, description)
                        VALUES(?, ?, ?::entry_type, ?, ?, ?, ?, ?)
                        RETURNING id, group_id AS groupId, user_id AS userId, type, category_id AS categoryId,
                                  tag_slug AS tagSlug, amount as amount_original, occurred_at AS occurredAt, description, created_at AS createdAt
                        """, new DataClassRowMapper<>(BookOperations.class),
                groupId, userId, type.name(), categoryId, tagSlug, amount, occurredAt, description);
    }
}
