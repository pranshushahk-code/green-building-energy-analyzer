package com.yourproject.energyanalyzer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yourproject.energyanalyzer.SolarPanel;

public interface SolarPanelRepository extends JpaRepository<SolarPanel, Long> {
    List<SolarPanel> findByBuildingId(Long buildingId);
}
