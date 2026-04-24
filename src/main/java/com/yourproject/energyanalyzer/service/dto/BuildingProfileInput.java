package com.yourproject.energyanalyzer.service.dto;

import java.util.List;

public record BuildingProfileInput(String name, List<ApplianceInput> appliances, List<SolarPanelInput> solarPanels) {
    public BuildingProfileInput {
        appliances = appliances == null ? List.of() : List.copyOf(appliances);
        solarPanels = solarPanels == null ? List.of() : List.copyOf(solarPanels);
    }
}
