package com.amincars.service;

import com.amincars.domain.vehicle.Vehicle;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.UserAccountRepository;
import com.amincars.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserAccountRepository userRepository;

    public VehicleService(VehicleRepository vehicleRepository, UserAccountRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    private Long ownerId(String email) {
        Long id = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();
        if (id == null) {
            throw new IllegalStateException("User id is not assigned");
        }
        return id;
    }

    @Transactional
    public Vehicle create(String email, Vehicle v) {
        v = new Vehicle(ownerId(email), v.getMakeId(), v.getModelId(), v.getYear(), v.getEngine(),
                v.getTransmission(), v.getFuelType(), v.getMileageKm(), v.getColor(), v.getVin());
        return vehicleRepository.save(v);
    }

    public Vehicle get(Long id) {
        Vehicle v = vehicleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("VEHICLE_NOT_FOUND", "Vehicle not found"));
        if (v.isDeleted()) throw new ResourceNotFoundException("VEHICLE_NOT_FOUND", "Vehicle not found");
        return v;
    }

    public Page<Vehicle> list(Specification<Vehicle> spec, Pageable pageable) {
        return vehicleRepository.findAll(spec, pageable);
    }

    public Page<Vehicle> myVehicles(String email, Pageable pageable) {
        return vehicleRepository.findByOwnerIdAndDeletedAtIsNull(ownerId(email), pageable);
    }

    @Transactional
    public Vehicle update(String email, Long id, Vehicle input) {
        Vehicle v = get(id);
        if (!v.getOwnerId().equals(ownerId(email))) {
            throw new AccessDeniedException("Forbidden");
        }
        v.setMakeId(input.getMakeId());
        v.setModelId(input.getModelId());
        v.setYear(input.getYear());
        v.setEngine(input.getEngine());
        v.setTransmission(input.getTransmission());
        v.setFuelType(input.getFuelType());
        v.setMileageKm(input.getMileageKm());
        v.setColor(input.getColor());
        v.setVin(input.getVin());
        return vehicleRepository.save(v);
    }

    @Transactional
    public void delete(String email, Long id) {
        Vehicle v = get(id);
        if (!v.getOwnerId().equals(ownerId(email))) {
            throw new AccessDeniedException("Forbidden");
        }
        v.softDelete();
        vehicleRepository.save(v);
    }
}
