package com.yourproject.energyanalyzer.service.dto;

public record SolarPanelInput(String name, int numberOfPanels, double wattagePerPanel, double effectiveSunlightHours) {
}
