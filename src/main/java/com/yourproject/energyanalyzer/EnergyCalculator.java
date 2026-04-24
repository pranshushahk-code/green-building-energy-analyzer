package com.yourproject.energyanalyzer;

public class EnergyCalculator {

    public static double calculateMonthlyKWh(Building building, int days) {
        if (building == null || days < 0) {
            throw new IllegalArgumentException("Building must not be null and days must be non-negative");
        }
        return building.getTotalDailyConsumptionKWh() * days;
    }

    public static double calculateMonthlyBill(Building building, int days, BillingConfig config) {
        if (building == null || config == null || days < 0) {
            throw new IllegalArgumentException("Building, config, and days must be valid");
        }
        double monthlyKWh = calculateMonthlyKWh(building, days);
        return calculateTieredBill(monthlyKWh, config);
    }

    private static double calculateTieredBill(double usageKWh, BillingConfig config) {
        double remaining = usageKWh;
        double bill = 0.0;

        double tier1 = Math.min(remaining, config.getTier1Threshold());
        bill += tier1 * config.getTier1Rate();
        remaining -= tier1;

        if (remaining > 0) {
            double tier2Capacity = Math.max(0.0, config.getTier2Threshold() - config.getTier1Threshold());
            double tier2 = Math.min(remaining, tier2Capacity);
            bill += tier2 * config.getTier2Rate();
            remaining -= tier2;
        }

        if (remaining > 0) {
            bill += remaining * config.getTier3Rate();
        }

        return bill;
    }
}