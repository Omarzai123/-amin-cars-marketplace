package com.amincars.repository;

import com.amincars.domain.vehicle.Vehicle;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class VehicleSpecifications {
    public static Specification<Vehicle> notDeleted() {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> cb.isNull(root.get("deletedAt"));
    }
    public static Specification<Vehicle> makeId(Long makeId) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> makeId == null ? cb.conjunction() : cb.equal(root.get("makeId"), makeId);
    }
    public static Specification<Vehicle> modelId(Long modelId) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> modelId == null ? cb.conjunction() : cb.equal(root.get("modelId"), modelId);
    }
    public static Specification<Vehicle> fuelType(String fuelType) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> (fuelType == null || fuelType.isBlank()) ? cb.conjunction() : cb.equal(root.get("fuelType"), fuelType);
    }
    public static Specification<Vehicle> transmission(String t) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> (t == null || t.isBlank()) ? cb.conjunction() : cb.equal(root.get("transmission"), t);
    }
    public static Specification<Vehicle> color(String color) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> (color == null || color.isBlank()) ? cb.conjunction() : cb.equal(root.get("color"), color);
    }
    public static Specification<Vehicle> yearBetween(Integer min, Integer max) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            if (min == null && max == null) return cb.conjunction();
            if (min == null) return cb.lessThanOrEqualTo(root.get("year"), max.shortValue());
            if (max == null) return cb.greaterThanOrEqualTo(root.get("year"), min.shortValue());
            return cb.between(root.get("year"), min.shortValue(), max.shortValue());
        };
    }
    public static Specification<Vehicle> mileageBetween(Integer min, Integer max) {
        return (Root<Vehicle> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            if (min == null && max == null) return cb.conjunction();
            if (min == null) return cb.lessThanOrEqualTo(root.get("mileageKm"), max);
            if (max == null) return cb.greaterThanOrEqualTo(root.get("mileageKm"), min);
            return cb.between(root.get("mileageKm"), min, max);
        };
    }
}
