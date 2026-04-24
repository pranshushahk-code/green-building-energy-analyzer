package com.yourproject.energyanalyzer.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.yourproject.energyanalyzer.repository.BuildingRepository;
import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.dto.ApplianceInput;
import com.yourproject.energyanalyzer.service.dto.BuildingProfileInput;
import com.yourproject.energyanalyzer.service.dto.SolarPanelInput;

import java.util.List;

@Configuration
public class SampleDataInitializer {
    private static final Logger logger = LoggerFactory.getLogger(SampleDataInitializer.class);

    @Bean
    CommandLineRunner seedSampleBuildings(BuildingRepository buildingRepository, BuildingService buildingService) {
        return args -> {
            if (buildingRepository.count() > 0) {
                logger.info("Skipping sample data initialization because buildings already exist.");
                return;
            }

            logger.info("Seeding sample buildings for first-time application startup.");

            buildingService.createBuildingProfile(new BuildingProfileInput(
                "Building A - Efficient Apartment",
                List.of(
                    new ApplianceInput("LED Lighting", 120, 6),
                    new ApplianceInput("Inverter Refrigerator", 180, 24),
                    new ApplianceInput("Ceiling Fans", 180, 8),
                    new ApplianceInput("Laptop Workstation", 90, 7)
                ),
                List.of(
                    new SolarPanelInput("Balcony Solar Kit", 2, 250, 4.5)
                )
            ));

            buildingService.createBuildingProfile(new BuildingProfileInput(
                "Building B - High Consumption Household",
                List.of(
                    new ApplianceInput("Living Room AC", 2200, 10),
                    new ApplianceInput("Bedroom AC", 1800, 9),
                    new ApplianceInput("Electric Water Heater", 3000, 3),
                    new ApplianceInput("Clothes Dryer", 2500, 1.5),
                    new ApplianceInput("Entertainment System", 400, 6),
                    new ApplianceInput("Refrigerator", 250, 24)
                ),
                List.of()
            ));

            buildingService.createBuildingProfile(new BuildingProfileInput(
                "Building C - Green Showcase",
                List.of(
                    new ApplianceInput("Central HVAC", 2500, 8),
                    new ApplianceInput("Office Lighting", 600, 10),
                    new ApplianceInput("Smart Appliances Cluster", 900, 6),
                    new ApplianceInput("EV Charging", 3200, 2),
                    new ApplianceInput("Server and Networking", 500, 24),
                    new ApplianceInput("Water Pump", 750, 2)
                ),
                List.of(
                    new SolarPanelInput("Rooftop Solar Array", 18, 450, 5.5)
                )
            ));

            logger.info("Sample buildings seeded successfully.");
        };
    }
}
