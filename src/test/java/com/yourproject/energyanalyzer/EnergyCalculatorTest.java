package com.yourproject.energyanalyzer;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class EnergyCalculatorTest {

    @Test
    public void testCalculateMonthlyKWh() {
        Building building = new Building("Test Building");
        Appliance fridge = new Appliance("Fridge", 100, 24); // 100W * 24h = 2.4 kWh/day consumption
        building.addAppliance(fridge);
        
        double monthly = EnergyCalculator.calculateMonthlyKWh(building, 30);
        assertEquals(72.0, monthly, 0.01); // 2.4 * 30
    }
    
    @Test
    public void testCalculateMonthlyBill() {
        Building building = new Building("Test Building");
        Appliance fridge = new Appliance("Fridge", 100, 24);
        building.addAppliance(fridge);
        
        BillingConfig config = new BillingConfig(100, 0.10, 200, 0.15, 0.20);
        double bill = EnergyCalculator.calculateMonthlyBill(building, 30, config);
        // 72 kWh, all in tier1: 72 * 0.10 = 7.2
        assertEquals(7.2, bill, 0.01);
    }
}
