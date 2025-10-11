package ru.semavin.financebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.semavin.financebot.models.entities.Group;
import ru.semavin.financebot.service.repository.GroupRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;

    public Group getByName(String name) {
        return groupRepository.findByName(name).orElse(null);
    }

    public void createGroup(String name, UUID userId) {
        groupRepository.create(name, userId);
    }
}
