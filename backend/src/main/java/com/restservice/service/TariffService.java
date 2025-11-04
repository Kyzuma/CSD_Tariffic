package com.restservice.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restservice.dto.TariffCategoryTrend;
import com.restservice.dto.TariffInsightsResponse;
import com.restservice.dto.TariffTimelineEvent;
import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;

@Service
public class TariffService {
    private final TariffRepository repo;
    private final BilateralTradeTermTypeService tradeTermTypeService;

    public TariffService(TariffRepository repo, BilateralTradeTermTypeService tradeTermTypeService) {
        this.repo = repo;
        this.tradeTermTypeService = tradeTermTypeService;
    }

    // Get the list of all Tariffs
    @Transactional
    public List<Tariff> getAll() {
        return repo.findAll();
    }

    @Transactional
    public CursorPage<Tariff> getPublicPage(Integer cursor, int limit) {
        int pageSize = Math.max(1, Math.min(limit, 200));
        Pageable pageable = PageRequest.of(0, pageSize + 1, Sort.by(Sort.Direction.ASC, "tariffId"));
        List<Tariff> fetched = repo.findPageAfter(cursor, pageable);

        Map<Integer, Tariff> unique = new LinkedHashMap<>();
        for (Tariff tariff : fetched) {
            if (tariff != null && tariff.getTariffId() != null) {
                unique.putIfAbsent(tariff.getTariffId(), tariff);
            }
        }

        List<Tariff> uniqueList = new ArrayList<>(unique.values());
        boolean hasMore = uniqueList.size() > pageSize;
        Integer nextCursor = null;

        if (hasMore) {
            Tariff lastForCursor = uniqueList.get(pageSize - 1);
            nextCursor = lastForCursor != null ? lastForCursor.getTariffId() : null;
            uniqueList = new ArrayList<>(uniqueList.subList(0, pageSize));
        }

        return new CursorPage<>(List.copyOf(uniqueList), nextCursor, hasMore);
    }

    // Get by each tariff_id (according to db design)
    @Transactional(readOnly = true)
    public Tariff getById(Integer tariffId) {
        return repo.findDetailedByTariffId(tariffId).orElse(null);
    }

    @Transactional
    public List<Tariff> findActiveByRouteAndHs(String originIso, String destinationIso, String hsCode) {
        if (destinationIso == null || destinationIso.isBlank()) {
            return List.of();
        }
        return repo.findActiveByRouteAndHs(
                (originIso == null || originIso.isBlank()) ? null : originIso.trim().toUpperCase(),
                destinationIso.trim().toUpperCase(), (hsCode == null || hsCode.isBlank()) ? null : hsCode.trim(),
                LocalDateTime.now());
    }

    @Transactional
    public Tariff update(Integer id, Tariff updatedTariff) {
        Tariff existing = repo.findDetailedByTariffId(id).orElse(null);
        if (existing != null) {
            existing.setRate(updatedTariff.getRate());
            existing.setDescription(updatedTariff.getDescription());
            existing.setStartDate(updatedTariff.getStartDate());
            existing.setEndDate(updatedTariff.getEndDate());

            String existingType = existing.getType();
            String incomingType = updatedTariff.getType();
            if (incomingType != null && !incomingType.isBlank()) {
                String normalizedIncoming = tradeTermTypeService.requireExisting(incomingType);
                if (existingType != null && !existingType.equals(normalizedIncoming)) {
                    throw new IllegalArgumentException("Trade term type cannot be changed once created.");
                }
                existingType = normalizedIncoming;
            } else if (existingType == null || existingType.isBlank()) {
                throw new IllegalArgumentException("Trade term type is required.");
            }
            existingType = tradeTermTypeService.requireExisting(existingType);
            existing.setType(existingType);
            existing.setAppliesToAllHsCodes(updatedTariff.isAppliesToAllHsCodes());
            existing.getHsCodes().clear();
            if (!existing.isAppliesToAllHsCodes() && updatedTariff.getHsCodes() != null) {
                existing.getHsCodes().addAll(updatedTariff.getHsCodes());
            }
            existing.setOriginCountry(updatedTariff.getOriginCountry());
            existing.setDestinationCountry(updatedTariff.getDestinationCountry());
            return repo.save(existing);
        }
        return null;
    }

    // Delete selected tarrif by tarrif_id
    public void delete(Integer tarrif_id) {
        repo.deleteById(tarrif_id);
    }

    public List<Tariff> findByHsCodeString(String hsCode) {
        if (hsCode == null || hsCode.isBlank()) {
            return List.of();
        }
        return repo.findByHsCodeIncludingUniversal(hsCode);
    }

    public List<Tariff> findActiveTariffs() {
        return repo.findActiveTariffs(LocalDateTime.now());
    }

    public List<Tariff> findByStartDateToday() {
        return repo.findByStartDateToday(LocalDateTime.now());
    }

    public List<Tariff> findByStartDate(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            return List.of();
        }
        return repo.findByStartDateBetween(startDate, endDate);
    }

    public List<Tariff> findByHsCodeAndDestinationCountry(HsCode hsCode, Country destination) {
        if (hsCode == null || destination == null || destination.getId() == null) {
            return List.of();
        }
        return repo.findByHsCodeAndDestinationCountryId(hsCode.getHsCode(), destination.getId());
    }

    public List<Tariff> findActiveTariffsByHsCodeAndDestination(String hsCode, Long destinationCountryId) {
        if (hsCode == null || hsCode.isBlank() || destinationCountryId == null) {
            return List.of();
        }
        return repo.findActiveTariffsByHsCodeAndDestination(hsCode, destinationCountryId, LocalDateTime.now());
    }

    public List<Tariff> findActiveTariffsByHsCode(String hsCode) {
        if (hsCode == null || hsCode.isBlank()) {
            return List.of();
        }
        return repo.findActiveTariffsByHsCode(hsCode, LocalDateTime.now());
    }

    @Transactional
    public List<Tariff> findActiveConflicts(Tariff candidate) {
        if (candidate == null || candidate.getDestinationCountry() == null
                || candidate.getDestinationCountry().getIsocode() == null) {
            return List.of();
        }

        List<Tariff> existing;
        if (candidate.getOriginCountry() != null && candidate.getOriginCountry().getIsocode() != null) {
            existing = repo.findByOriginIsoAndDestinationIso(candidate.getOriginCountry().getIsocode(),
                    candidate.getDestinationCountry().getIsocode());
        } else if (candidate.getDestinationCountry().getId() != null) {
            existing = repo.findByDestinationCountryId(candidate.getDestinationCountry().getId());
        } else {
            return List.of();
        }

        Comparator<Tariff> byStartDate = Comparator.comparing(Tariff::getStartDate,
                Comparator.nullsLast(Comparator.naturalOrder()));

        return existing.stream().filter(t -> overlapsOnHsCodes(t, candidate)).filter(t -> t.getEndDate() == null)
                .sorted(byStartDate).toList();
    }

    @Transactional
    public Tariff create(Tariff tariff) {
        return doCreateWithRules(tariff, false);
    }

    @Transactional
    public Tariff createWithHistory(Tariff newTariff, boolean confirm) {
        return doCreateWithRules(newTariff, confirm);
    }

    private Tariff doCreateWithRules(Tariff newTariff, boolean confirm) {
        if (newTariff == null || newTariff.getDestinationCountry() == null) {
            throw new IllegalArgumentException("Destination country is required for a trade term.");
        }

        if (!newTariff.isAppliesToAllHsCodes()
                && (newTariff.getHsCodes() == null || newTariff.getHsCodes().isEmpty())) {
            throw new IllegalStateException("At least one HS code is required when appliesToAllHsCodes is false.");
        }

        if (newTariff.isAppliesToAllHsCodes() && newTariff.getHsCodes() != null) {
            newTariff.getHsCodes().clear();
        }

        String normalizedType = tradeTermTypeService.requireExisting(newTariff.getType());
        newTariff.setType(normalizedType);

        if (newTariff.getEndDate() != null && !newTariff.getEndDate().isAfter(newTariff.getStartDate())) {
            throw new IllegalStateException("End date must be after start date for the new tariff.");
        }

        List<Tariff> existing = Collections.emptyList();
        if (newTariff.getOriginCountry() != null && newTariff.getOriginCountry().getIsocode() != null) {
            existing = repo.findByOriginIsoAndDestinationIso(newTariff.getOriginCountry().getIsocode(),
                    newTariff.getDestinationCountry().getIsocode());
        } else if (newTariff.getDestinationCountry().getId() != null) {
            existing = repo.findByDestinationCountryId(newTariff.getDestinationCountry().getId());
        }

        for (Tariff old : existing) {
            if (!overlapsOnHsCodes(old, newTariff)) {
                continue;
            }
            if (old.getEndDate() == null) {
                if (!confirm) {
                    throw new IllegalStateException(
                            "Conflict detected: active tariff exists. Confirm to proceed with creation.");
                }
                continue;
            }
            // Historical tariffs with end dates are allowed to overlap; keep for reference
            // only.
        }
        return repo.save(newTariff);
    }

    @Transactional
    public List<Tariff> getAllSortedByRate(String order) {
        if ("desc".equalsIgnoreCase(order)) {
            return repo.findAllOrderByRateDesc();
        } else {
            return repo.findAllOrderByRateAsc();
        }
    }

    @Transactional
    public TariffInsightsResponse getInsights() {
        LocalDateTime now = LocalDateTime.now();

        long totalTariffs = repo.countTariffs();
        long activeTariffs = repo.countActiveTariffs(now);
        long originMarkets = repo.countOriginMarkets();
        long destinationMarkets = repo.countDestinationMarkets();
        LocalDateTime lastUpdated = repo.findLatestStartDate();

        List<TariffCategoryTrend> categoryTrends = repo.findCategoryTrends();
        if (categoryTrends.size() > 4) {
            categoryTrends = categoryTrends.subList(0, 4);
        }

        List<TariffTimelineEvent> recentAdjustments = repo.findTop5ByOrderByStartDateDesc().stream()
                .map(TariffTimelineEvent::fromStart).toList();

        List<TariffTimelineEvent> upcomingReviews = repo.findTop5ByEndDateAfterOrderByEndDateAsc(now).stream()
                .map(TariffTimelineEvent::fromEnd).toList();

        return new TariffInsightsResponse(totalTariffs, activeTariffs, originMarkets, destinationMarkets, lastUpdated,
                categoryTrends, recentAdjustments, upcomingReviews);
    }

    public record CursorPage<T>(List<T> items, Integer nextCursor, boolean hasMore) {
    }

    private boolean overlapsOnHsCodes(Tariff left, Tariff right) {
        if (left == null || right == null) {
            return false;
        }
        if (left.isAppliesToAllHsCodes() || right.isAppliesToAllHsCodes()) {
            return true;
        }
        Set<String> leftCodes = left.getHsCodes() == null
                ? Collections.emptySet()
                : left.getHsCodes().stream().map(HsCode::getHsCode).collect(Collectors.toSet());
        Set<String> rightCodes = right.getHsCodes() == null
                ? Collections.emptySet()
                : right.getHsCodes().stream().map(HsCode::getHsCode).collect(Collectors.toSet());
        leftCodes.retainAll(rightCodes);
        return !leftCodes.isEmpty();
    }
}
