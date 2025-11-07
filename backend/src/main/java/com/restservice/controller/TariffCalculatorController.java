package com.restservice.controller;

import com.restservice.model.DestinationCharge;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.service.DestinationChargeService;
import com.restservice.service.TariffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/calculator")
@Tag(name = "Tariff Calculator", description = "Tariff and destination charge calculations")
public class TariffCalculatorController {

    private final TariffService tariffService;
    private final DestinationChargeService destinationChargeService;

    public TariffCalculatorController(TariffService tariffService, DestinationChargeService destinationChargeService) {
        this.tariffService = tariffService;
        this.destinationChargeService = destinationChargeService;
    }

    @GetMapping({"/charges", "/public/charges"})
    @Operation(summary = "Return tariff and destination charge breakdown for a route")
    public ChargeBreakdownResponse getChargeBreakdown(@RequestParam(required = false) String hsCode,
            @RequestParam(required = false) String originIso, @RequestParam String destinationIso) {
        String trimmedHsCode = StringUtils.hasText(hsCode) ? hsCode.trim() : null;

        List<TradeTermCharge> tradeTerms = tariffService
                .findActiveByRouteAndHs(originIso, destinationIso, trimmedHsCode).stream().filter(Objects::nonNull)
                .map(TradeTermCharge::from).sorted(Comparator.comparing(TradeTermCharge::type)
                        .thenComparing(TradeTermCharge::rate, Comparator.reverseOrder()))
                .toList();

        List<DestinationChargeSummary> destinationCharges = destinationChargeService
                .findByHsCodeAndDestinationIso(trimmedHsCode, destinationIso).stream().filter(Objects::nonNull)
                .map(DestinationChargeSummary::from)
                .sorted(Comparator.comparing(DestinationChargeSummary::taxType, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(DestinationChargeSummary::rate, Comparator.reverseOrder()))
                .toList();

        return new ChargeBreakdownResponse(tradeTerms, destinationCharges);
    }

    public record ChargeBreakdownResponse(List<TradeTermCharge> tradeTerms,
            List<DestinationChargeSummary> destinationCharges) {
    }

    public record TradeTermCharge(Integer id, String type, double rate, boolean appliesToAllHsCodes,
            List<String> hsCodes, String description, String originIso, String destinationIso, LocalDateTime startDate,
            LocalDateTime endDate) {

        static TradeTermCharge from(Tariff tariff) {
            if (tariff == null) {
                return null;
            }
            double rateValue = toDouble(tariff.getRate());
            List<String> codes = extractHsCodes(tariff.getHsCodes());
            String originIso = tariff.getOriginCountry() != null ? tariff.getOriginCountry().getIsocode() : null;
            String destinationIso = tariff.getDestinationCountry() != null
                    ? tariff.getDestinationCountry().getIsocode()
                    : null;
            return new TradeTermCharge(tariff.getTariffId(), tariff.getType(), rateValue,
                    tariff.isAppliesToAllHsCodes(), codes, tariff.getDescription(), originIso, destinationIso,
                    tariff.getStartDate(), tariff.getEndDate());
        }
    }

    public record DestinationChargeSummary(Long id, String taxType, double rate, boolean appliesToAllHsCodes,
            List<String> hsCodes, String countryIso) {

        static DestinationChargeSummary from(DestinationCharge charge) {
            if (charge == null) {
                return null;
            }
            double rateValue = toDouble(charge.getRate());
            List<String> codes = extractHsCodes(charge.getHsCodes());
            String destinationIso = charge.getCountry() != null ? charge.getCountry().getIsocode() : null;
            return new DestinationChargeSummary(charge.getId(), charge.getTaxType(), rateValue,
                    charge.isAppliesToAllHsCodes(), codes, destinationIso);
        }
    }

    private static double toDouble(BigDecimal value) {
        if (value == null) {
            return 0d;
        }
        return value.doubleValue();
    }

    private static List<String> extractHsCodes(Iterable<HsCode> codes) {
        if (codes == null) {
            return List.of();
        }
        List<String> collected = new ArrayList<>();
        for (HsCode code : codes) {
            if (code != null && StringUtils.hasText(code.getHsCode())) {
                collected.add(code.getHsCode().trim());
            }
        }
        collected.sort(String::compareTo);
        return List.copyOf(collected);
    }
}
