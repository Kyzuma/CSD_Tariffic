package com.restservice.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.restservice.dto.TariffCategoryTrend;
import com.restservice.dto.TariffInsightsResponse;
import com.restservice.dto.TariffTimelineEvent;
import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;

import jakarta.transaction.Transactional;

@Service
public class TariffService {
    private TariffRepository repo;

    public TariffService(TariffRepository repo) {
        this.repo = repo;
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
    @Transactional
    public Tariff getById(Integer tariff_id) {
        return repo.findById(tariff_id).orElse(null);
    }

    public Tariff update(Integer id, Tariff updatedTariff) {
        Tariff existing = repo.findById(id).orElse(null);
        if (existing != null) {
            existing.setRate(updatedTariff.getRate());
            existing.setDescription(updatedTariff.getDescription());
            existing.setStartDate(updatedTariff.getStartDate());
            existing.setEndDate(updatedTariff.getEndDate());
            existing.setHsCode(updatedTariff.getHsCode());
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
        return repo.findByHsCodeString(hsCode);
    }

    public List<Tariff> findActiveTariffs() {
        return repo.findActiveTariffs(LocalDateTime.now());
    }

    public List<Tariff> findByStartDateToday() {
        return repo.findByStartDateToday(LocalDateTime.now());
    }

    public List<Tariff> findByHsCodeAndDestinationCountry(HsCode hsCode, Country destination) {
        return repo.findByHsCodeAndDestinationCountry(hsCode, destination);
    }

    public List<Tariff> findActiveTariffsByHsCodeAndDestination(String hsCode, Long destinationCountryId) {
        return repo.findActiveTariffsByHsCodeAndDestination(hsCode, destinationCountryId, LocalDateTime.now());
    }

    public List<Tariff> findActiveTariffsByHsCode(String hsCode) {
        return repo.findActiveTariffsByHsCode(hsCode, LocalDateTime.now());
    }

    @Transactional
    public Tariff findActiveConflict(String hsCode, String originIso, String destIso) {
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(hsCode, originIso, destIso);
        return existing.stream().filter(t -> t.getEndDate() == null).findFirst().orElse(null);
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
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(newTariff.getHsCode().getHsCode(),
                newTariff.getOriginCountry().getIsocode(), newTariff.getDestinationCountry().getIsocode());
        if (newTariff.getEndDate() != null && !newTariff.getEndDate().isAfter(newTariff.getStartDate())) {
            throw new IllegalStateException("End date must be after start date for the new tariff.");
        }

        for (Tariff old : existing) {
            if (old.getEndDate() == null) {
                if (confirm) {
                    old.setEndDate(newTariff.getStartDate());
                    repo.save(old);
                } else {
                    throw new IllegalStateException("Conflict detected: active tariff exists. Confirm to close it.");
                }
            } else {
                if (!newTariff.getStartDate().isAfter(old.getEndDate())) {
                    throw new IllegalStateException("New start date must be after existing tariff period: "
                            + old.getStartDate() + " - " + old.getEndDate());
                }
            }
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
}
