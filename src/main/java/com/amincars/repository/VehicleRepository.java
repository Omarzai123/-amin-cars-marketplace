package com.amincars.repository;

import com.amincars.domain.vehicle.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    Page<Vehicle> findByOwnerIdAndDeletedAtIsNull(Long ownerId, Pageable pageable);
    Page<Vehicle> findByDeletedAtIsNull(Pageable pageable);
}
