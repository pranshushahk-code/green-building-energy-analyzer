package com.yourproject.energyanalyzer.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.yourproject.energyanalyzer.Appliance;
import com.yourproject.energyanalyzer.Building;
import com.yourproject.energyanalyzer.service.dto.InsightView;

@Service
public class BuildingInsightsService {
    public List<InsightView> generateInsights(Building building) {
        List<InsightView> insights = new ArrayList<>();

        double consumption = building.getTotalDailyConsumptionKWh();
        double production = building.getTotalDailyProductionKWh();
        double netEnergy = building.getNetDailyEnergyKWh();
        double solarCoverage = consumption == 0 ? 100.0 : (production / consumption) * 100.0;

        if (netEnergy > 0) {
            insights.add(insight("Cost", "Daily demand exceeds on-site generation. Expanding solar capacity or shifting heavy loads to daylight hours would reduce grid dependence."));
        } else if (netEnergy < 0) {
            insights.add(insight("Carbon", "This building is producing more energy than it consumes on a daily basis. Battery storage or net-metering analysis would be a strong next optimization."));
        } else {
            insights.add(insight("Efficiency", "Consumption and production are currently balanced. This is a good baseline for testing appliance upgrades and tariff sensitivity."));
        }

        if (solarCoverage < 40) {
            insights.add(insight("Carbon", "Solar coverage is below 40%. Consider additional roof panels or reducing peak appliance demand to improve sustainability impact."));
        } else if (solarCoverage >= 80) {
            insights.add(insight("Efficiency", "Solar coverage is strong. The next value opportunity is usually efficiency tuning rather than raw generation expansion."));
        }

        building.getAppliances().stream()
            .max(Comparator.comparingDouble(Appliance::calculateDailyConsumptionKWh))
            .ifPresent(appliance -> {
                if (appliance.calculateDailyConsumptionKWh() >= 4.0) {
                    insights.add(insight("Efficiency", appliance.getName() + " is the highest daily load. An inverter-based or high-efficiency replacement would likely produce the biggest savings."));
                }
            });

        boolean longRunningLoad = building.getAppliances().stream()
            .anyMatch(appliance -> appliance.getDailyUsageHours() >= 12);
        if (longRunningLoad) {
            insights.add(insight("Efficiency", "One or more appliances run for 12+ hours per day. Scheduling, smart controls, or sensor automation could lower waste without reducing comfort."));
        }

        boolean hvacHeavyLoad = building.getAppliances().stream()
            .anyMatch(appliance -> appliance.getName().toLowerCase().contains("ac")
                || appliance.getName().toLowerCase().contains("hvac")
                || appliance.getName().toLowerCase().contains("cool"));
        if (hvacHeavyLoad && solarCoverage < 60) {
            insights.add(insight("Cost", "Cooling equipment appears to be a major contributor while solar coverage is still limited. Daytime HVAC tuning and insulation upgrades would likely outperform small tariff tweaks."));
        }

        boolean standbyPattern = building.getAppliances().stream()
            .anyMatch(appliance -> appliance.getDailyUsageHours() >= 20 && appliance.calculateDailyConsumptionKWh() <= 2.5);
        if (standbyPattern) {
            insights.add(insight("Efficiency", "There are long-duration low-to-medium loads that may indicate standby waste. Smart plugs or shutdown policies could trim continuous background consumption."));
        }

        if (consumption <= 10) {
            insights.add(insight("Carbon", "Overall demand is already moderate. This profile is a good candidate for carbon-footprint storytelling and sustainability benchmarking in your dashboard."));
        }

        if (insights.isEmpty()) {
            insights.add(insight("Efficiency", "No major inefficiencies were detected. Keep tracking seasonal usage patterns to uncover future optimization opportunities."));
        }

        return insights;
    }

    private InsightView insight(String category, String message) {
        return new InsightView(category, message);
    }
}
