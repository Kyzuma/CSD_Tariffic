package com.restservice.dto;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import com.restservice.model.Tariff;

public record TariffTimelineEvent(Integer tariffId, String hsCode, String description, String origin,
        String destination, LocalDateTime effectiveDate, Double rate, Type type) {

    public enum Type {
        INTRODUCED, EXPIRING
    }

    public static TariffTimelineEvent fromStart(Tariff tariff) {
        return new TariffTimelineEvent(tariff.getTariffId(), resolveHsCodeLabel(tariff), tariff.getDescription(),
                tariff.getOriginCountry() != null ? tariff.getOriginCountry().getName() : "Global",
                tariff.getDestinationCountry() != null ? tariff.getDestinationCountry().getName() : "Unknown",
                tariff.getStartDate(), tariff.getRate() != null ? tariff.getRate().doubleValue() : null,
                Type.INTRODUCED);
    }

    public static TariffTimelineEvent fromEnd(Tariff tariff) {
        return new TariffTimelineEvent(tariff.getTariffId(), resolveHsCodeLabel(tariff), tariff.getDescription(),
                tariff.getOriginCountry() != null ? tariff.getOriginCountry().getName() : "Global",
                tariff.getDestinationCountry() != null ? tariff.getDestinationCountry().getName() : "Unknown",
                tariff.getEndDate(), tariff.getRate() != null ? tariff.getRate().doubleValue() : null, Type.EXPIRING);
    }

    private static String resolveHsCodeLabel(Tariff tariff) {
        if (tariff == null) {
            return null;
        }
        if (tariff.isAppliesToAllHsCodes()) {
            return "All HS codes";
        }
        return tariff.getHsCodes().stream().map(code -> code.getHsCode()).sorted().collect(Collectors.joining(", "));
    }
}
