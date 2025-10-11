package ru.semavin.financebot.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.semavin.financebot.models.entities.UserAccount;
import ru.semavin.financebot.service.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public UserAccount getById(Long id) {
        return userRepository.getByTegId(id);
    }

    public UserAccount create(Long id, String username) {
        return userRepository.upsert(id, username);
    }
}
