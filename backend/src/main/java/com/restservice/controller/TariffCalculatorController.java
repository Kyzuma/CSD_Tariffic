package com.restservice.controller;

import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.model.Tax;
import com.restservice.service.TariffService;
import com.restservice.service.TaxService;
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
public class TariffCalculatorController {

    private final TariffService tariffService;
    private final TaxService taxService;

    public TariffCalculatorController(TariffService tariffService, TaxService taxService) {
        this.tariffService = tariffService;
        this.taxService = taxService;
    }

    @GetMapping("/charges")
    public ChargeBreakdownResponse getChargeBreakdown(@RequestParam(required = false) String hsCode,
            @RequestParam(required = false) String originIso, @RequestParam String destinationIso) {
        String trimmedHsCode = StringUtils.hasText(hsCode) ? hsCode.trim() : null;

        List<TradeTermCharge> tradeTerms = tariffService
                .findActiveByRouteAndHs(originIso, destinationIso, trimmedHsCode).stream().filter(Objects::nonNull)
                .map(TradeTermCharge::from).sorted(Comparator.comparing(TradeTermCharge::type)
                        .thenComparing(TradeTermCharge::rate, Comparator.reverseOrder()))
                .toList();

        List<DestinationCharge> destinationCharges = taxService
                .findByHsCodeAndDestinationIso(trimmedHsCode, destinationIso).stream().filter(Objects::nonNull)
                .map(DestinationCharge::from)
                .sorted(Comparator.comparing(DestinationCharge::taxType, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(DestinationCharge::rate, Comparator.reverseOrder()))
                .toList();

        return new ChargeBreakdownResponse(tradeTerms, destinationCharges);
    }

    public record ChargeBreakdownResponse(List<TradeTermCharge> tradeTerms,
            List<DestinationCharge> destinationCharges) {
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

    public record DestinationCharge(Long id, String taxType, double rate, boolean appliesToAllHsCodes,
            List<String> hsCodes, String countryIso) {

        static DestinationCharge from(Tax tax) {
            if (tax == null) {
                return null;
            }
            double rateValue = toDouble(tax.getRate());
            List<String> codes = extractHsCodes(tax.getHsCodes());
            String destinationIso = tax.getCountry() != null ? tax.getCountry().getIsocode() : null;
            return new DestinationCharge(tax.getId(), tax.getTaxType(), rateValue, tax.isAppliesToAllHsCodes(), codes,
                    destinationIso);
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
