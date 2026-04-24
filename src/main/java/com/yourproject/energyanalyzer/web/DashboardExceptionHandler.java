package com.yourproject.energyanalyzer.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.yourproject.energyanalyzer.service.BuildingNotFoundException;
import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.InvalidBillingConfigurationException;
import com.yourproject.energyanalyzer.service.InvalidBuildingProfileException;

@ControllerAdvice(annotations = Controller.class)
public class DashboardExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(DashboardExceptionHandler.class);

    private final BuildingService buildingService;

    public DashboardExceptionHandler(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @ExceptionHandler({InvalidBuildingProfileException.class, InvalidBillingConfigurationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationException(RuntimeException exception, Model model) {
        logger.warn("Validation error rendered on dashboard: {}", exception.getMessage());
        populateDefaults(model);
        model.addAttribute("errorMessage", exception.getMessage());
        return "dashboard";
    }

    @ExceptionHandler({IllegalArgumentException.class, ArithmeticException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidMathOrArgument(RuntimeException exception, Model model) {
        logger.warn("Invalid request or calculation error: {}", exception.getMessage());
        populateDefaults(model);
        model.addAttribute("errorMessage", exception.getMessage());
        return "dashboard";
    }

    @ExceptionHandler(BuildingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleBuildingNotFound(BuildingNotFoundException exception, Model model) {
        logger.warn("Requested building was not found: {}", exception.getMessage());
        populateDefaults(model);
        model.addAttribute("errorMessage", exception.getMessage());
        return "dashboard";
    }

    private void populateDefaults(Model model) {
        if (!model.containsAttribute("buildingForm")) {
            model.addAttribute("buildingForm", new BuildingProfileForm());
        }
        if (!model.containsAttribute("billingForm")) {
            model.addAttribute("billingForm", new BillingSettingsForm());
        }
        model.addAttribute("buildingSummaries", buildingService.getBuildingSummaries());
    }
}
