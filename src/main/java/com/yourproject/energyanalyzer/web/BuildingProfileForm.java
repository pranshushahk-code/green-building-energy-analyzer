package com.yourproject.energyanalyzer.web;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public class BuildingProfileForm {
    private Long id;

    @NotBlank(message = "Building name is required")
    private String name = "";

    @Valid
    private List<ApplianceForm> appliances = new ArrayList<>();

    @Valid
    private List<SolarPanelForm> solarPanels = new ArrayList<>();

    public BuildingProfileForm() {
        ensureMinimumRows();
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ApplianceForm> getAppliances() {
        return appliances;
    }

    public void setAppliances(List<ApplianceForm> appliances) {
        this.appliances = appliances == null ? new ArrayList<>() : appliances;
    }

    public List<SolarPanelForm> getSolarPanels() {
        return solarPanels;
    }

    public void setSolarPanels(List<SolarPanelForm> solarPanels) {
        this.solarPanels = solarPanels == null ? new ArrayList<>() : solarPanels;
    }

    public void ensureMinimumRows() {
        while (appliances.size() < 3) {
            appliances.add(new ApplianceForm());
        }
        while (solarPanels.size() < 3) {
            solarPanels.add(new SolarPanelForm());
        }
    }
}
