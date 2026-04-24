package com.yourproject.energyanalyzer.service.dto;

import java.util.List;

public record BuildingDashboardView(
    Long id,
    String name,
    List<ApplianceView> appliances,
    List<SolarPanelView> solarPanels,
    double totalDailyConsumptionKWh,
    double totalDailyProductionKWh,
    double netDailyEnergyKWh,
    double estimatedMonthlyConsumptionKWh,
    double estimatedMonthlyProductionKWh,
    double projectedMonthlyBill,
    double solarCoveragePercent,
    double estimatedMonthlyCarbonReductionKg,
    String energyStatus,
    List<InsightView> insights
) {
    public record ApplianceView(
        String name,
        double wattage,
        double dailyUsageHours,
        double dailyConsumptionKWh
    ) {
    }

    public record SolarPanelView(
        String name,
        int numberOfPanels,
        double wattagePerPanel,
        double effectiveSunlightHours,
        double dailyProductionKWh
    ) {
    }
}
