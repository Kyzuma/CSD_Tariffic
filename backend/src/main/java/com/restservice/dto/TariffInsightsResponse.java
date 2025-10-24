package com.restservice.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TariffInsightsResponse(long totalTariffs, long activeTariffs, long originMarkets, long destinationMarkets,
        LocalDateTime lastUpdated, List<TariffCategoryTrend> categoryTrends,
        List<TariffTimelineEvent> recentAdjustments, List<TariffTimelineEvent> upcomingReviews) {

    public TariffInsightsResponse {
        categoryTrends = categoryTrends != null ? List.copyOf(categoryTrends) : List.of();
        recentAdjustments = recentAdjustments != null ? List.copyOf(recentAdjustments) : List.of();
        upcomingReviews = upcomingReviews != null ? List.copyOf(upcomingReviews) : List.of();
    }
}
