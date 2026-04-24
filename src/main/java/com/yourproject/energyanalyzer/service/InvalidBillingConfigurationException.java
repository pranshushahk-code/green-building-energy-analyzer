package com.yourproject.energyanalyzer.service;

public class InvalidBillingConfigurationException extends RuntimeException {
    public InvalidBillingConfigurationException(String message) {
        super(message);
    }
}
