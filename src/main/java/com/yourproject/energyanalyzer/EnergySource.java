package com.yourproject.energyanalyzer;

public interface EnergySource {
    // Returns the daily energy contribution in kWh for the source's own calculation model.
    double calculateDailyKWh();
    
    // Returns a descriptive name for the source
    String getName();
    
    // Returns the type (e.g., "Appliance" or "SolarPanel") for categorization
    String getType();
}
