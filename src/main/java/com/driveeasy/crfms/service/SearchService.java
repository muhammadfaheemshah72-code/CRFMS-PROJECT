package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Search by city, branch, dates, category, price and transmission with live availability. */
@Service
public class SearchService {

    private final VehicleRepository vehicles;
    private final AvailabilityService availability;

    public SearchService(VehicleRepository vehicles, AvailabilityService availability) {
        this.vehicles = vehicles;
        this.availability = availability;
    }

    public List<SearchResult> search(String city, Long branchId, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
                                     Transmission transmission, LocalDateTime start, LocalDateTime end) {
        boolean hasDates = start != null && end != null && end.isAfter(start);
        Set<Long> busy = hasDates ? availability.unavailableIds(start, end) : Set.of();
        long days = 1;
        if (hasDates) {
            days = Math.max(1, (Duration.between(start, end).toMinutes() + 1439) / 1440);
        }
        List<SearchResult> out = new ArrayList<>();
        for (Vehicle v : vehicles.findByActiveTrueOrderByMakeAscModelAsc()) {
            if (city != null && !city.isBlank() && !v.getBranch().getCity().equalsIgnoreCase(city.trim())) {
                continue;
            }
            if (branchId != null && !v.getBranch().getId().equals(branchId)) {
                continue;
            }
            if (categoryId != null && !v.getCategory().getId().equals(categoryId)) {
                continue;
            }
            if (transmission != null && v.getTransmission() != transmission) {
                continue;
            }
            if (minPrice != null && v.getDailyRate().compareTo(minPrice) < 0) {
                continue;
            }
            if (maxPrice != null && v.getDailyRate().compareTo(maxPrice) > 0) {
                continue;
            }
            SearchResult r = new SearchResult();
            r.vehicle = v;
            r.estimate = v.getDailyRate().multiply(BigDecimal.valueOf(days));
            if (v.getStatus() == VehicleStatus.UNDER_MAINTENANCE) {
                r.available = false;
                r.note = "Under maintenance";
            } else if (hasDates && busy.contains(v.getId())) {
                r.available = false;
                r.note = "Not free for these dates";
            } else {
                r.available = true;
                r.note = hasDates ? "Available for your dates" : "Choose dates to check availability";
            }
            out.add(r);
        }
        out.sort(Comparator.comparing((SearchResult r) -> !r.available)
                .thenComparing(r -> r.vehicle.getDailyRate()));
        return out;
    }
}
