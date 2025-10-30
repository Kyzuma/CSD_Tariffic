package com.restservice.repository;

import com.restservice.model.Tax;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxRepository extends JpaRepository<Tax, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Tax t SET t.taxType = :newType WHERE t.taxType = :oldType")
    int updateType(@Param("oldType") String oldType, @Param("newType") String newType);
}
