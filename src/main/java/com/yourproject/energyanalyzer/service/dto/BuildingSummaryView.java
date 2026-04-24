package com.yourproject.energyanalyzer.service.dto;

public record BuildingSummaryView(
    Long id,
    String name,
    int applianceCount,
    int solarPanelCount,
    double dailyConsumptionKWh,
    double dailyProductionKWh,
    double netDailyEnergyKWh
) {
}
