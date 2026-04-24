package com.yourproject.energyanalyzer;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.yourproject.energyanalyzer.repository.BuildingRepository;
import com.yourproject.energyanalyzer.service.BuildingInsightsService;
import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.InvalidBuildingProfileException;
import com.yourproject.energyanalyzer.service.dto.BuildingProfileInput;

class BuildingServiceValidationTest {

    @Test
    void rejectsProfileWithoutAnyEnergySources() {
        BuildingRepository repository = mock(BuildingRepository.class);
        BuildingService buildingService = new BuildingService(repository, new BuildingInsightsService());

        BuildingProfileInput input = new BuildingProfileInput("Empty Building", List.of(), List.of());

        assertThrows(InvalidBuildingProfileException.class, () -> buildingService.createBuildingProfile(input));
    }

    @Test
    void rejectsUpdateWhenBuildingDoesNotExist() {
        BuildingRepository repository = mock(BuildingRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        BuildingService buildingService = new BuildingService(repository, new BuildingInsightsService());

        BuildingProfileInput input = new BuildingProfileInput("Missing", List.of(), List.of(new com.yourproject.energyanalyzer.service.dto.SolarPanelInput("Array", 2, 300, 5.0)));

        assertThrows(com.yourproject.energyanalyzer.service.BuildingNotFoundException.class, () -> buildingService.updateBuildingProfile(99L, input));
    }
}
