package com.yourproject.energyanalyzer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "solar_panels")
public class SolarPanel implements EnergySource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int numberOfPanels;

    @Column(nullable = false)
    private double wattagePerPanel;

    @Column(nullable = false)
    private double effectiveSunlightHours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    protected SolarPanel() {
    }

    public SolarPanel(String name, int numberOfPanels, double wattagePerPanel) {
        this(name, numberOfPanels, wattagePerPanel, 5.0); // default 5 hours
    }

    public SolarPanel(String name, int numberOfPanels, double wattagePerPanel, double effectiveSunlightHours) {
        this.name = name;
        this.numberOfPanels = numberOfPanels;
        this.wattagePerPanel = wattagePerPanel;
        this.effectiveSunlightHours = effectiveSunlightHours;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getNumberOfPanels() {
        return numberOfPanels;
    }

    public double getWattagePerPanel() {
        return wattagePerPanel;
    }

    public double getEffectiveSunlightHours() {
        return effectiveSunlightHours;
    }

    public Building getBuilding() {
        return building;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNumberOfPanels(int numberOfPanels) {
        this.numberOfPanels = numberOfPanels;
    }

    public void setWattagePerPanel(double wattagePerPanel) {
        this.wattagePerPanel = wattagePerPanel;
    }

    public void setEffectiveSunlightHours(double effectiveSunlightHours) {
        this.effectiveSunlightHours = effectiveSunlightHours;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    @Override
    public double calculateDailyKWh() {
        return (numberOfPanels * wattagePerPanel * effectiveSunlightHours) / 1000;
    }

    @Override
    public String getType() {
        return "SolarPanel";
    }
}
