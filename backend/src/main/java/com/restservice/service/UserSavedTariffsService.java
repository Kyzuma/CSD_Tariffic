package com.restservice.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.restservice.model.UserSavedTariffs;
import com.restservice.repository.UserSavedTariffsRepository;

@Service
public class UserSavedTariffsService {

    private final UserSavedTariffsRepository repo;

    public UserSavedTariffsService(UserSavedTariffsRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public UserSavedTariffs create(UserSavedTariffs userSavedTariffs) {
        if (userSavedTariffs == null) {
            throw new IllegalArgumentException("Payload is required.");
        }

        if (!StringUtils.hasText(userSavedTariffs.getHsCodeLabel())) {
            userSavedTariffs.setHsCodeLabel("All HS codes");
        }

        return repo.save(userSavedTariffs);
    }

    public List<UserSavedTariffs> getByUUID(String uuid) {
        return repo.findByUuid(uuid);
    }

    public UserSavedTariffs getById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }
}
