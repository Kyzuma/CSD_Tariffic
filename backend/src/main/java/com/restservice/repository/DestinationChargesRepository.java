package com.restservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.restservice.model.DestinationCharges;

@Repository
public interface DestinationChargesRepository extends JpaRepository<DestinationCharges, Long> {
}
