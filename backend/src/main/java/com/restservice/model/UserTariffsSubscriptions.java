package com.restservice.model;

import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.IdClass;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import jakarta.persistence.Column;

@Entity
@Table(name = "user_tariff_subscriptions")
@IdClass(UserTariffsSubscriptionsId.class)
@Data
@NoArgsConstructor
public class UserTariffsSubscriptions {
    @Id
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Id
    @Column(name = "tariff_id", nullable = false)
    private Integer tariffId;

    @ManyToOne
    @JoinColumn(name = "tariff_id", insertable = false, updatable = false)
    private Tariff tariff;

    @Column(name = "subscription_date", nullable = false)
    private LocalDateTime subscriptionDate;
}
