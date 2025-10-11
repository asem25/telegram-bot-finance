package ru.semavin.financebot.service.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.semavin.financebot.models.entities.Group;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class GroupRepository {
    private final JdbcTemplate jdbc;

    public Group create(String name, UUID ownerId) {
        return jdbc.queryForObject("""
                INSERT INTO app_group(name, owner_id)
                VALUES(?, ?)
                RETURNING id, name, owner_id AS ownerId, created_at AS createdAt
                """, new DataClassRowMapper<>(Group.class), name, ownerId);
    }

    public void addMember(UUID groupId, UUID userId) {
        jdbc.update("""
                INSERT INTO group_member(user_id, group_id)
                VALUES(?, ?) ON CONFLICT DO NOTHING
                """, userId, groupId);
    }

    public Optional<Group> findByName(String name) {
        var list = jdbc.query("""
                SELECT id, name, owner_id AS ownerId, created_at AS createdAt
                FROM app_group WHERE name=?
                """, new DataClassRowMapper<>(Group.class), name);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Group> findById(UUID id) {
        var list = jdbc.query("""
                SELECT id, name, owner_id AS ownerId, created_at AS createdAt
                FROM app_group WHERE id=?
                """, new DataClassRowMapper<>(Group.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
