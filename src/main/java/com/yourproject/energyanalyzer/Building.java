package com.yourproject.energyanalyzer;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "buildings")
public class Building {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Appliance> appliances;

    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SolarPanel> solarPanels;

    protected Building() {
        this.appliances = new ArrayList<>();
        this.solarPanels = new ArrayList<>();
    }

    public Building(String name) {
        this();
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Appliance> getAppliances() {
        return new ArrayList<>(appliances);
    }

    public List<SolarPanel> getSolarPanels() {
        return new ArrayList<>(solarPanels);
    }

    public void addAppliance(Appliance appliance) {
        appliances.add(appliance);
        appliance.setBuilding(this);
    }

    public void removeAppliance(Appliance appliance) {
        appliances.remove(appliance);
        appliance.setBuilding(null);
    }

    public void addSolarPanel(SolarPanel solarPanel) {
        solarPanels.add(solarPanel);
        solarPanel.setBuilding(this);
    }

    public void removeSolarPanel(SolarPanel solarPanel) {
        solarPanels.remove(solarPanel);
        solarPanel.setBuilding(null);
    }

    public double getTotalDailyConsumptionKWh() {
        return appliances.stream()
            .mapToDouble(Appliance::calculateDailyConsumptionKWh)
            .sum();
    }

    public double getTotalDailyProductionKWh() {
        return solarPanels.stream()
            .mapToDouble(SolarPanel::calculateDailyKWh)
            .sum();
    }

    public double getNetDailyEnergyKWh() {
        return getTotalDailyConsumptionKWh() - getTotalDailyProductionKWh();
    }
}
