package com.restservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.UserTariffsSubscriptions;
import com.restservice.repository.UserTariffsSubscriptionsRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class UserTariffsSubscriptionsService {
    private UserTariffsSubscriptionsRepository userTariffsSubscriptionsRepository;

    public UserTariffsSubscriptionsService(UserTariffsSubscriptionsRepository userTariffsSubscriptionsRepository) {
        this.userTariffsSubscriptionsRepository = userTariffsSubscriptionsRepository;
    }

    @Transactional
    public void subscribe(String userId, Integer tariffId) {
        UserTariffsSubscriptions subscription = new UserTariffsSubscriptions();
        subscription.setUserId(userId);
        subscription.setTariffId(tariffId);
        subscription.setSubscriptionDate(LocalDateTime.now());
        userTariffsSubscriptionsRepository.save(subscription);
    }

    @Transactional
    public void unsubscribe(String userId, Integer tariffId) {
        // Delete the subscription (no error if it doesn't exist)
        userTariffsSubscriptionsRepository.deleteByUserIdAndTariffId(userId, tariffId);
    }
    public List<UserTariffsSubscriptions> getUserSubscriptions(String userId) {
        return userTariffsSubscriptionsRepository.findByUserId(userId);
    }
    public List<String> getSubscribersForTariff(Integer tariffId) {
        return userTariffsSubscriptionsRepository.findUserIdsByTariffId(tariffId);
    }
}
