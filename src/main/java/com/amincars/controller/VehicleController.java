package com.amincars.controller;

import com.amincars.domain.vehicle.Vehicle;
import com.amincars.repository.VehicleSpecifications;
import com.amincars.service.VehicleService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<?> create(Authentication auth, @RequestBody VehicleRequest req) {
        Vehicle v = toVehicle(req);
        return ResponseEntity.ok(vehicleService.create(auth.getName(), v));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.get(id));
    }

    @GetMapping
    public ResponseEntity<Page<Vehicle>> list(@RequestParam(required = false) Long makeId,
                                              @RequestParam(required = false) Long modelId,
                                              @RequestParam(required = false) String fuelType,
                                              @RequestParam(required = false) String transmission,
                                              @RequestParam(required = false) String color,
                                              @RequestParam(required = false) Integer minYear,
                                              @RequestParam(required = false) Integer maxYear,
                                              @RequestParam(required = false) Integer minMileage,
                                              @RequestParam(required = false) Integer maxMileage,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(defaultValue = "id") String sortBy,
                                              @RequestParam(defaultValue = "ASC") String sortDir) {
        Specification<Vehicle> spec = Specification.allOf(
                VehicleSpecifications.notDeleted(),
                VehicleSpecifications.makeId(makeId),
                VehicleSpecifications.modelId(modelId),
                VehicleSpecifications.fuelType(fuelType),
                VehicleSpecifications.transmission(transmission),
                VehicleSpecifications.color(color),
                VehicleSpecifications.yearBetween(minYear, maxYear),
                VehicleSpecifications.mileageBetween(minMileage, maxMileage));
        org.springframework.data.domain.Sort sort = sortDir.equalsIgnoreCase("DESC")
                ? org.springframework.data.domain.Sort.by(sortBy).descending()
                : org.springframework.data.domain.Sort.by(sortBy).ascending();
        return ResponseEntity.ok(vehicleService.list(spec, PageRequest.of(page, Math.min(size, 100), sort)));
    }

    @GetMapping("/my-listings")
    public ResponseEntity<Page<Vehicle>> mine(Authentication auth,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(vehicleService.myVehicles(auth.getName(), PageRequest.of(page, size)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(Authentication auth, @PathVariable Long id, @RequestBody VehicleRequest req) {
        return ResponseEntity.ok(vehicleService.update(auth.getName(), id, toVehicle(req)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable Long id) {
        vehicleService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    private Vehicle toVehicle(VehicleRequest r) {
        return new Vehicle(null, r.makeId(), r.modelId(), r.year(), r.engine(), r.transmission(),
                r.fuelType(), r.mileageKm(), r.color(), r.vin());
    }

    public record VehicleRequest(Long makeId, Long modelId, short year, String engine, String transmission,
                                 String fuelType, int mileageKm, String color, String vin) {}
}
