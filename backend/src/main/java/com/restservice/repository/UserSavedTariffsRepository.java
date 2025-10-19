package com.restservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restservice.model.UserSavedTariffs;

@Repository
public interface UserSavedTariffsRepository extends JpaRepository<UserSavedTariffs, Integer> {

    List<UserSavedTariffs> findByUuid(String uuid);

}
