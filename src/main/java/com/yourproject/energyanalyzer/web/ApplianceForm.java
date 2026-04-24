package com.yourproject.energyanalyzer.web;

public class ApplianceForm {
    private String name = "";

    private double wattage;

    private double dailyUsageHours;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getWattage() {
        return wattage;
    }

    public void setWattage(double wattage) {
        this.wattage = wattage;
    }

    public double getDailyUsageHours() {
        return dailyUsageHours;
    }

    public void setDailyUsageHours(double dailyUsageHours) {
        this.dailyUsageHours = dailyUsageHours;
    }
}
