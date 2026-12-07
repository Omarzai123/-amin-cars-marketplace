package com.amincars.repository;

import com.amincars.domain.vehicle.Make;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MakeRepository extends JpaRepository<Make, Long> {

    List<Make> findAllByOrderByNameEnAsc();
}