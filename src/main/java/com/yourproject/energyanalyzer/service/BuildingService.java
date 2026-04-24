package com.yourproject.energyanalyzer.service;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yourproject.energyanalyzer.Appliance;
import com.yourproject.energyanalyzer.BillingConfig;
import com.yourproject.energyanalyzer.Building;
import com.yourproject.energyanalyzer.EnergyCalculator;
import com.yourproject.energyanalyzer.SolarPanel;
import com.yourproject.energyanalyzer.repository.BuildingRepository;
import com.yourproject.energyanalyzer.service.dto.ApplianceInput;
import com.yourproject.energyanalyzer.service.dto.BuildingDashboardView;
import com.yourproject.energyanalyzer.service.dto.BuildingProfileInput;
import com.yourproject.energyanalyzer.service.dto.BuildingSummaryView;
import com.yourproject.energyanalyzer.service.dto.SolarPanelInput;

@Service
@Transactional(readOnly = true)
public class BuildingService {
    private static final double GRID_EMISSION_FACTOR_KG_PER_KWH = 0.82;
    private static final Logger logger = LoggerFactory.getLogger(BuildingService.class);

    private final BuildingRepository buildingRepository;
    private final BuildingInsightsService buildingInsightsService;

    public BuildingService(BuildingRepository buildingRepository, BuildingInsightsService buildingInsightsService) {
        this.buildingRepository = buildingRepository;
        this.buildingInsightsService = buildingInsightsService;
    }

    @Transactional
    @SuppressWarnings("null")
    public Building createBuildingProfile(BuildingProfileInput input) {
        validate(input);

        Building building = buildAggregate(input);
        Building savedBuilding = buildingRepository.save(building);
        logger.info("Created building profile '{}' with {} appliances and {} solar groups.",
            savedBuilding.getName(),
            savedBuilding.getAppliances().size(),
            savedBuilding.getSolarPanels().size());
        return savedBuilding;
    }

    @Transactional
    public Building updateBuildingProfile(Long id, BuildingProfileInput input) {
        validate(input);

        Building existingBuilding = getBuildingProfile(id);
        existingBuilding.setName(input.name());

        existingBuilding.getAppliances().forEach(existingBuilding::removeAppliance);
        input.appliances().forEach(applianceInput ->
            existingBuilding.addAppliance(new Appliance(
                applianceInput.name(),
                applianceInput.wattage(),
                applianceInput.dailyUsageHours()))
        );

        existingBuilding.getSolarPanels().forEach(existingBuilding::removeSolarPanel);
        input.solarPanels().forEach(solarPanelInput ->
            existingBuilding.addSolarPanel(new SolarPanel(
                solarPanelInput.name(),
                solarPanelInput.numberOfPanels(),
                solarPanelInput.wattagePerPanel(),
                solarPanelInput.effectiveSunlightHours()))
        );

        Building updatedBuilding = buildingRepository.save(existingBuilding);
        logger.info("Updated building profile '{}' (id={}).", updatedBuilding.getName(), updatedBuilding.getId());
        return updatedBuilding;
    }

    private Building buildAggregate(BuildingProfileInput input) {
        Building building = new Building(input.name());
        input.appliances().forEach(applianceInput ->
            building.addAppliance(new Appliance(
                applianceInput.name(),
                applianceInput.wattage(),
                applianceInput.dailyUsageHours()))
        );
        input.solarPanels().forEach(solarPanelInput ->
            building.addSolarPanel(new SolarPanel(
                solarPanelInput.name(),
                solarPanelInput.numberOfPanels(),
                solarPanelInput.wattagePerPanel(),
                solarPanelInput.effectiveSunlightHours()))
        );
        return building;
    }

    public Building getBuildingProfile(Long id) {
        Objects.requireNonNull(id, "Building id must not be null");
        Building building = buildingRepository.findById(id)
            .orElseThrow(() -> new BuildingNotFoundException(id));
        @SuppressWarnings("unused")
        int applianceCount = building.getAppliances().size();
        @SuppressWarnings("unused")
        int solarPanelCount = building.getSolarPanels().size();
        return building;
    }

    public List<Building> getAllBuildingProfiles() {
        return buildingRepository.findAll();
    }

    public List<BuildingSummaryView> getBuildingSummaries() {
        logger.debug("Preparing dashboard summaries for {} building profiles.", buildingRepository.count());
        return buildingRepository.findAll().stream()
            .map(this::toSummaryView)
            .toList();
    }

    public BuildingDashboardView getDashboardView(Long id) {
        return getDashboardView(id, BillingConfig.DEFAULT);
    }

    public BuildingDashboardView getDashboardView(Long id, BillingConfig billingConfig) {
        Building building = getBuildingProfile(id);
        double dailyConsumption = building.getTotalDailyConsumptionKWh();
        double dailyProduction = building.getTotalDailyProductionKWh();
        double netDailyEnergy = building.getNetDailyEnergyKWh();
        double monthlyConsumption = dailyConsumption * 30;
        double monthlyProduction = dailyProduction * 30;
        double projectedMonthlyBill = EnergyCalculator.calculateMonthlyBill(building, 30, billingConfig);
        double solarCoveragePercent = dailyConsumption == 0 ? 100.0 : Math.min((dailyProduction / dailyConsumption) * 100, 100.0);
        double estimatedMonthlyCarbonReductionKg = Math.min(monthlyConsumption, monthlyProduction) * GRID_EMISSION_FACTOR_KG_PER_KWH;

        return new BuildingDashboardView(
            building.getId(),
            building.getName(),
            building.getAppliances().stream()
                .map(appliance -> new BuildingDashboardView.ApplianceView(
                    appliance.getName(),
                    appliance.getWattage(),
                    appliance.getDailyUsageHours(),
                    appliance.calculateDailyConsumptionKWh()))
                .toList(),
            building.getSolarPanels().stream()
                .map(solarPanel -> new BuildingDashboardView.SolarPanelView(
                    solarPanel.getName(),
                    solarPanel.getNumberOfPanels(),
                    solarPanel.getWattagePerPanel(),
                    solarPanel.getEffectiveSunlightHours(),
                    solarPanel.calculateDailyKWh()))
                .toList(),
            dailyConsumption,
            dailyProduction,
            netDailyEnergy,
            monthlyConsumption,
            monthlyProduction,
            projectedMonthlyBill,
            solarCoveragePercent,
            estimatedMonthlyCarbonReductionKg,
            determineEnergyStatus(netDailyEnergy),
            buildingInsightsService.generateInsights(building)
        );
    }

    @Transactional
    public void deleteBuildingProfile(Long id) {
        Objects.requireNonNull(id, "Building id must not be null");
        if (!buildingRepository.existsById(id)) {
            throw new BuildingNotFoundException(id);
        }
        buildingRepository.deleteById(id);
        logger.info("Deleted building profile with id={}.", id);
    }

    private void validate(BuildingProfileInput input) {
        if (input == null) {
            throw new InvalidBuildingProfileException("Building profile input must not be null.");
        }
        if (input.name() == null || input.name().isBlank()) {
            throw new InvalidBuildingProfileException("Building name must not be blank.");
        }
        if (input.appliances().isEmpty() && input.solarPanels().isEmpty()) {
            throw new InvalidBuildingProfileException("Add at least one appliance or one solar panel group before saving the building profile.");
        }

        validateAppliances(input.appliances());
        validateSolarPanels(input.solarPanels());
    }

    private void validateAppliances(List<ApplianceInput> appliances) {
        for (ApplianceInput appliance : appliances) {
            if (appliance.name() == null || appliance.name().isBlank()) {
                throw new InvalidBuildingProfileException("Appliance name must not be blank.");
            }
            if (appliance.wattage() <= 0 || appliance.dailyUsageHours() < 0) {
                throw new InvalidBuildingProfileException("Appliance wattage must be positive and usage hours must be non-negative.");
            }
        }
    }

    private void validateSolarPanels(List<SolarPanelInput> solarPanels) {
        for (SolarPanelInput solarPanel : solarPanels) {
            if (solarPanel.name() == null || solarPanel.name().isBlank()) {
                throw new InvalidBuildingProfileException("Solar panel name must not be blank.");
            }
            if (solarPanel.numberOfPanels() <= 0 || solarPanel.wattagePerPanel() <= 0 || solarPanel.effectiveSunlightHours() < 0) {
                throw new InvalidBuildingProfileException("Solar panel values must be positive, with sunlight hours non-negative.");
            }
        }
    }

    private BuildingSummaryView toSummaryView(Building building) {
        return new BuildingSummaryView(
            building.getId(),
            building.getName(),
            building.getAppliances().size(),
            building.getSolarPanels().size(),
            building.getTotalDailyConsumptionKWh(),
            building.getTotalDailyProductionKWh(),
            building.getNetDailyEnergyKWh()
        );
    }

    private String determineEnergyStatus(double netDailyEnergyKWh) {
        if (netDailyEnergyKWh < 0) {
            return "Net energy exporter";
        }
        if (netDailyEnergyKWh > 0) {
            return "Net grid importer";
        }
        return "Balanced energy profile";
    }
}
