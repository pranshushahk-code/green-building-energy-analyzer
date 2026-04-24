package com.yourproject.energyanalyzer;

public class BillingConfig {
    public static final BillingConfig DEFAULT = new BillingConfig(100, 0.10, 300, 0.15, 0.20);

    private final double tier1Threshold;
    private final double tier1Rate;
    private final double tier2Threshold;
    private final double tier2Rate;
    private final double tier3Rate;
    
    public BillingConfig(double tier1Threshold, double tier1Rate, double tier2Threshold, double tier2Rate, double tier3Rate) {
        validate(tier1Threshold, tier1Rate, tier2Threshold, tier2Rate, tier3Rate);
        this.tier1Threshold = tier1Threshold;
        this.tier1Rate = tier1Rate;
        this.tier2Threshold = tier2Threshold;
        this.tier2Rate = tier2Rate;
        this.tier3Rate = tier3Rate;
    }
    
    public double getTier1Threshold() {
        return tier1Threshold;
    }
    
    public double getTier1Rate() {
        return tier1Rate;
    }
    
    public double getTier2Threshold() {
        return tier2Threshold;
    }
    
    public double getTier2Rate() {
        return tier2Rate;
    }
    
    public double getTier3Rate() {
        return tier3Rate;
    }

    private static void validate(double tier1Threshold, double tier1Rate, double tier2Threshold, double tier2Rate, double tier3Rate) {
        if (tier1Threshold < 0 || tier2Threshold < 0) {
            throw new IllegalArgumentException("Billing thresholds must be non-negative.");
        }
        if (tier2Threshold < tier1Threshold) {
            throw new IllegalArgumentException("Tier 2 threshold must be greater than or equal to tier 1 threshold.");
        }
        if (tier1Rate < 0 || tier2Rate < 0 || tier3Rate < 0) {
            throw new IllegalArgumentException("Billing rates must be non-negative.");
        }
    }
}
