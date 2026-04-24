package com.yourproject.energyanalyzer.service;

public class InvalidBuildingProfileException extends RuntimeException {
    public InvalidBuildingProfileException(String message) {
        super(message);
    }
}
