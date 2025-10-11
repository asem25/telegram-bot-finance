package ru.semavin.financebot.service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.semavin.financebot.models.entities.UserAccount;

@Repository
@RequiredArgsConstructor
public class UserRepository {
    private final JdbcTemplate jdbc;

    public UserAccount upsert(Long tgUserId, String username) {
        var list = jdbc.query("""
                SELECT id, tg_user_id AS tgUserId, username, created_at AS createdAt
                FROM user_account WHERE tg_user_id=?
                """, new DataClassRowMapper<>(UserAccount.class), tgUserId);
        if (!list.isEmpty()) {
            jdbc.update("UPDATE user_account SET username=? WHERE tg_user_id=?", username, tgUserId);
            return list.get(0);
        }
        return jdbc.queryForObject("""
                INSERT INTO user_account(tg_user_id, username)
                VALUES(?, ?)
                RETURNING id, tg_user_id AS tgUserId, username, created_at AS createdAt
                """, new DataClassRowMapper<>(UserAccount.class), tgUserId, username);
    }

    public UserAccount getByTegId(Long tgUserId) {
        var list = jdbc.query("""
                SELECT id, tg_user_id AS tgUserId, username, created_at AS createdAt
                FROM user_account WHERE tg_user_id=?
                """, new DataClassRowMapper<>(UserAccount.class), tgUserId);

        if (list.isEmpty()) {
            throw new IllegalArgumentException("Не найден user");
        }

        return list.get(0);
    }
}
