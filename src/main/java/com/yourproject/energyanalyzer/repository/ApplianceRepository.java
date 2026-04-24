package com.yourproject.energyanalyzer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yourproject.energyanalyzer.Appliance;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {
    List<Appliance> findByBuildingId(Long buildingId);
}
