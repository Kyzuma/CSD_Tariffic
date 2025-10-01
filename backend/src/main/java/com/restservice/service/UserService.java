package com.restservice.service;

import com.restservice.model.User;
import com.restservice.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public User create(String type, String name) {
        // Example guard (optional): ensure unique name
        repo.findByName(name).ifPresent(u -> {
            throw new IllegalArgumentException("User name already exists: " + name);
        });
        return repo.save(new User(type, name));
    }

    @Transactional(readOnly = true)
    public User get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<User> list(String type) {
        return (type == null || type.isBlank()) ? repo.findAll() : repo.findByType(type);
    }

    @Transactional
    public void delete(UUID id) {
        repo.deleteById(id);
    }
}
