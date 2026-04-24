package com.yourproject.energyanalyzer.web;

public class SolarPanelForm {
    private String name = "";

    private int numberOfPanels;

    private double wattagePerPanel;

    private double effectiveSunlightHours = 5.0;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNumberOfPanels() {
        return numberOfPanels;
    }

    public void setNumberOfPanels(int numberOfPanels) {
        this.numberOfPanels = numberOfPanels;
    }

    public double getWattagePerPanel() {
        return wattagePerPanel;
    }

    public void setWattagePerPanel(double wattagePerPanel) {
        this.wattagePerPanel = wattagePerPanel;
    }

    public double getEffectiveSunlightHours() {
        return effectiveSunlightHours;
    }

    public void setEffectiveSunlightHours(double effectiveSunlightHours) {
        this.effectiveSunlightHours = effectiveSunlightHours;
    }
}
