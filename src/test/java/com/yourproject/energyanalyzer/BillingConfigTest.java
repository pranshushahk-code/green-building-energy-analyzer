package com.yourproject.energyanalyzer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BillingConfigTest {

    @Test
    void rejectsDescendingThresholds() {
        assertThrows(IllegalArgumentException.class, () -> new BillingConfig(300, 0.10, 100, 0.15, 0.20));
    }

    @Test
    void rejectsNegativeRates() {
        assertThrows(IllegalArgumentException.class, () -> new BillingConfig(100, -0.10, 300, 0.15, 0.20));
    }

    @Test
    void acceptsValidTierConfiguration() {
        assertDoesNotThrow(() -> new BillingConfig(100, 0.10, 300, 0.15, 0.20));
    }
}
