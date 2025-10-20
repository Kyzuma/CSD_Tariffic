package com.restservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.UserSavedTariffs;
import com.restservice.repository.UserSavedTariffsRepository;

@Service
public class UserSavedTariffsService {

    private UserSavedTariffsRepository repo;

    public UserSavedTariffsService(UserSavedTariffsRepository repo) {
        this.repo = repo;
    }

    public UserSavedTariffs create(UserSavedTariffs userSavedTariffs) {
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
