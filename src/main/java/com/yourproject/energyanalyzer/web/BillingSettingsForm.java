package com.yourproject.energyanalyzer.web;

import jakarta.validation.constraints.DecimalMin;

public class BillingSettingsForm {
    @DecimalMin(value = "0.0", message = "Tier 1 threshold cannot be negative")
    private double tier1Threshold = 100;

    @DecimalMin(value = "0.0", message = "Tier 1 rate cannot be negative")
    private double tier1Rate = 0.10;

    @DecimalMin(value = "0.0", message = "Tier 2 threshold cannot be negative")
    private double tier2Threshold = 300;

    @DecimalMin(value = "0.0", message = "Tier 2 rate cannot be negative")
    private double tier2Rate = 0.15;

    @DecimalMin(value = "0.0", message = "Tier 3 rate cannot be negative")
    private double tier3Rate = 0.20;

    public double getTier1Threshold() {
        return tier1Threshold;
    }

    public void setTier1Threshold(double tier1Threshold) {
        this.tier1Threshold = tier1Threshold;
    }

    public double getTier1Rate() {
        return tier1Rate;
    }

    public void setTier1Rate(double tier1Rate) {
        this.tier1Rate = tier1Rate;
    }

    public double getTier2Threshold() {
        return tier2Threshold;
    }

    public void setTier2Threshold(double tier2Threshold) {
        this.tier2Threshold = tier2Threshold;
    }

    public double getTier2Rate() {
        return tier2Rate;
    }

    public void setTier2Rate(double tier2Rate) {
        this.tier2Rate = tier2Rate;
    }

    public double getTier3Rate() {
        return tier3Rate;
    }

    public void setTier3Rate(double tier3Rate) {
        this.tier3Rate = tier3Rate;
    }
}
