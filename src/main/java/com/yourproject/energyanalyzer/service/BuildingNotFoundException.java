package com.yourproject.energyanalyzer.service;

public class BuildingNotFoundException extends RuntimeException {
    public BuildingNotFoundException(Long buildingId) {
        super("Building profile not found for id: " + buildingId);
    }
}
