package com.amincars.repository;

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingStatus;
import com.amincars.domain.listing.ModerationStatus;
import com.amincars.domain.vehicle.Vehicle;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ListingSpecifications {

    private ListingSpecifications() {
    }

    public static Specification<Listing> sellerId(Long sellerId) {
        return (root, query, cb) -> sellerId == null
                ? cb.conjunction()
                : cb.equal(root.get("seller").get("id"), sellerId);
    }

    public static Specification<Listing> notDeleted() {
        return (root, query, cb) -> cb.notEqual(root.get("status"), ListingStatus.DELETED);
    }

    public static Specification<Listing> publiclyVisible(boolean moderationEnabled) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(ListingStatus.PUBLISHED, ListingStatus.RESERVED));
            if (moderationEnabled) {
                predicates.add(cb.equal(root.get("moderationStatus"), ModerationStatus.APPROVED));
            } else {
                predicates.add(root.get("moderationStatus").in(ModerationStatus.NONE, ModerationStatus.APPROVED));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Listing> status(ListingStatus status) {
        return (root, query, cb) -> status == null
                ? cb.conjunction()
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Listing> province(String province) {
        return (root, query, cb) -> (province == null || province.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("province"), province);
    }

    public static Specification<Listing> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            if (min == null && max == null) {
                return cb.conjunction();
            }
            if (min == null) {
                return cb.lessThanOrEqualTo(root.get("priceAmount"), max);
            }
            if (max == null) {
                return cb.greaterThanOrEqualTo(root.get("priceAmount"), min);
            }
            return cb.between(root.get("priceAmount"), min, max);
        };
    }

    public static Specification<Listing> vehicleFilters(Long makeId, Long modelId, String fuelType,
                                                        String transmission, String color,
                                                        Integer minYear, Integer maxYear) {
        return (root, query, cb) -> {
            boolean hasVehicleFilter = makeId != null || modelId != null
                    || isPresent(fuelType) || isPresent(transmission) || isPresent(color)
                    || minYear != null || maxYear != null;
            if (!hasVehicleFilter) {
                return cb.conjunction();
            }
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Vehicle> vehicle = subquery.from(Vehicle.class);
            List<Predicate> predicates = new ArrayList<>();
            if (makeId != null) {
                predicates.add(cb.equal(vehicle.get("makeId"), makeId));
            }
            if (modelId != null) {
                predicates.add(cb.equal(vehicle.get("modelId"), modelId));
            }
            if (isPresent(fuelType)) {
                predicates.add(cb.equal(vehicle.get("fuelType"), fuelType));
            }
            if (isPresent(transmission)) {
                predicates.add(cb.equal(vehicle.get("transmission"), transmission));
            }
            if (isPresent(color)) {
                predicates.add(cb.equal(vehicle.get("color"), color));
            }
            if (minYear != null && maxYear != null) {
                predicates.add(cb.between(vehicle.get("year"), minYear.shortValue(), maxYear.shortValue()));
            } else if (minYear != null) {
                predicates.add(cb.greaterThanOrEqualTo(vehicle.get("year"), minYear.shortValue()));
            } else if (maxYear != null) {
                predicates.add(cb.lessThanOrEqualTo(vehicle.get("year"), maxYear.shortValue()));
            }
            subquery.select(vehicle.get("id")).where(predicates.toArray(new Predicate[0]));
            return root.get("vehicleId").in(subquery);
        };
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}