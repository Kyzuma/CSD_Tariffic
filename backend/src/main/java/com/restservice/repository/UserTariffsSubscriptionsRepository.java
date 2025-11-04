package com.restservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restservice.model.UserTariffsSubscriptions;
import com.restservice.model.UserTariffsSubscriptionsId;

@Repository
public interface UserTariffsSubscriptionsRepository
        extends
            JpaRepository<UserTariffsSubscriptions, UserTariffsSubscriptionsId> {

    // Find all subscriptions for a specific user (This is for frontend display)
    List<UserTariffsSubscriptions> findByUserId(String userId);

    // Delete subscription by user and tariff (This is for frontend bell button)
    void deleteByUserIdAndTariffId(String userId, Integer tariffId);

    // Get user IDs subscribed to a specific tariff (for notification service/cron
    // job)
    @Query("SELECT uts.userId FROM UserTariffsSubscriptions uts WHERE uts.tariffId = :tariffId")
    List<String> findUserIdsByTariffId(@Param("tariffId") Integer tariffId);
}
