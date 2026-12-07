package com.amincars.repository;

import com.amincars.domain.vehicle.VehicleModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleModelRepository extends JpaRepository<VehicleModel, Long> {

    List<VehicleModel> findByMakeIdOrderByNameEnAsc(Long makeId);
}