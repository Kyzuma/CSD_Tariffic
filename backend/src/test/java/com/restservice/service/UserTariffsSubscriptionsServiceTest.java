package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.UserTariffsSubscriptions;
import com.restservice.repository.UserTariffsSubscriptionsRepository;

@ExtendWith(MockitoExtension.class)
class UserTariffsSubscriptionsServiceTest {
    @Mock
    private UserTariffsSubscriptionsRepository repo;

    @InjectMocks
    public UserTariffsSubscriptionsService service;

    public UserTariffsSubscriptions sub1;
    public UserTariffsSubscriptions sub2;
    public UserTariffsSubscriptions sub3;

    @BeforeEach
    void setUp() {
        sub1 = new UserTariffsSubscriptions();
        sub1.setUserId("userId1");
        sub1.setTariffId(100);
        sub1.setSubscriptionDate(LocalDateTime.now());

        sub2 = new UserTariffsSubscriptions();
        sub2.setUserId("userId2");
        sub2.setTariffId(200);
        sub2.setSubscriptionDate(LocalDateTime.now());

        sub3 = new UserTariffsSubscriptions();
        sub3.setUserId("userId3");
        sub3.setTariffId(200);
        sub3.setSubscriptionDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create and save new subscription")

    void shouldSubscribeUserToTariff() {
        when(repo.save(any(UserTariffsSubscriptions.class))).thenAnswer(inv -> inv.getArgument(0));

        service.subscribe("userId1", 100);

        verify(repo, times(1)).save(any(UserTariffsSubscriptions.class));
    }

    @Test
    @DisplayName("Should delete the subscription when unsubscribe() is called")
    void shouldUnsubscribeUserFromTariff() {
        doNothing().when(repo).deleteByUserIdAndTariffId("userId2", 200);

        service.unsubscribe("userId2", 200);

        verify(repo, times(1)).deleteByUserIdAndTariffId("userId2", 200);
        verifyNoMoreInteractions(repo);
    }

    @Test
    @DisplayName("Should return list of subscriptions for given userId")
    void shouldReturnSubscriptionsForUser() {
        when(repo.findByUserId("userId1")).thenReturn(List.of(sub1));

        List<UserTariffsSubscriptions> result = service.getUserSubscriptions("userId1");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100, result.get(0).getTariffId());
        verify(repo).findByUserId("userId1");
    }

    @Test
    @DisplayName("Should return list of userIds for given tariffId")
    void shouldReturnSubscribersForTariff() {
        when(repo.findUserIdsByTariffId(200)).thenReturn(List.of("userId2", "userId3"));

        List<String> result = service.getSubscribersForTariff(200);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("userId2"));
        assertTrue(result.contains("userId3"));
        verify(repo).findUserIdsByTariffId(200);
    }
}
