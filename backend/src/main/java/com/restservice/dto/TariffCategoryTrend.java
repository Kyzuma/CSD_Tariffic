package com.restservice.dto;

public record TariffCategoryTrend(String categoryCode, String categoryDescription, long tariffCount,
        double averageRate) {
}
