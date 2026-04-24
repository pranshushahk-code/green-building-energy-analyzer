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
@Table(name = "appliances")
public class Appliance implements EnergySource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double wattage;

    @Column(nullable = false)
    private double dailyUsageHours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    protected Appliance() {
    }

    public Appliance(String name, double wattage, double dailyUsageHours) {
        this.name = name;
        this.wattage = wattage;
        this.dailyUsageHours = dailyUsageHours;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWattage() {
        return wattage;
    }

    public double getDailyUsageHours() {
        return dailyUsageHours;
    }

    public Building getBuilding() {
        return building;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWattage(double wattage) {
        this.wattage = wattage;
    }

    public void setDailyUsageHours(double dailyUsageHours) {
        this.dailyUsageHours = dailyUsageHours;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    @Override
    public double calculateDailyKWh() {
        return calculateDailyConsumptionKWh();
    }

    public double calculateDailyConsumptionKWh() {
        return (wattage * dailyUsageHours) / 1000;
    }

    @Override
    public String getType() {
        return "Appliance";
    }
}
