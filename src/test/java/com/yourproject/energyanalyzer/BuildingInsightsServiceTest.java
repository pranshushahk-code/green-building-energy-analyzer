package com.yourproject.energyanalyzer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.yourproject.energyanalyzer.service.dto.InsightView;
import com.yourproject.energyanalyzer.service.BuildingInsightsService;

class BuildingInsightsServiceTest {

    private final BuildingInsightsService insightsService = new BuildingInsightsService();

    @Test
    void generatesRecommendationsForHighDemandLowSolarProfile() {
        Building building = new Building("Research Hub");
        building.addAppliance(new Appliance("HVAC", 1800, 10));
        building.addAppliance(new Appliance("Server Rack Cooling", 1200, 14));
        building.addSolarPanel(new SolarPanel("Roof Array", 4, 300, 4.0));

        List<InsightView> insights = insightsService.generateInsights(building);

        assertFalse(insights.isEmpty());
        assertTrue(insights.stream().anyMatch(insight -> insight.message().contains("grid")));
        assertTrue(insights.stream().anyMatch(insight -> insight.message().contains("inverter-based") || insight.message().contains("high-efficiency")));
        assertTrue(insights.stream().anyMatch(insight -> insight.category().equals("Cost") || insight.category().equals("Efficiency")));
    }
}
