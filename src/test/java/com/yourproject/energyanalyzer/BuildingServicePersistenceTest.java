package com.yourproject.energyanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.yourproject.energyanalyzer.repository.BuildingRepository;
import com.yourproject.energyanalyzer.service.BuildingNotFoundException;
import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.dto.ApplianceInput;
import com.yourproject.energyanalyzer.service.dto.BuildingProfileInput;
import com.yourproject.energyanalyzer.service.dto.SolarPanelInput;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite:target/phase2-test.db",
    "spring.jpa.hibernate.ddl-auto=update"
})
class BuildingServicePersistenceTest {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private BuildingRepository buildingRepository;

    @BeforeEach
    void clearDatabase() {
        buildingRepository.deleteAll();
    }

    @Test
    void savesAndLoadsBuildingAggregateWithChildren() {
        BuildingProfileInput input = new BuildingProfileInput(
            "Green Tower",
            List.of(
                new ApplianceInput("HVAC", 1500, 8),
                new ApplianceInput("Lighting", 300, 10)
            ),
            List.of(
                new SolarPanelInput("Roof Array", 12, 400, 5.5)
            )
        );

        Building savedBuilding = buildingService.createBuildingProfile(input);
        Building loadedBuilding = buildingService.getBuildingProfile(savedBuilding.getId());

        assertNotNull(savedBuilding.getId());
        assertEquals("Green Tower", loadedBuilding.getName());
        assertEquals(2, loadedBuilding.getAppliances().size());
        assertEquals(1, loadedBuilding.getSolarPanels().size());
        assertEquals(15.0, loadedBuilding.getTotalDailyConsumptionKWh(), 0.01);
        assertEquals(26.4, loadedBuilding.getTotalDailyProductionKWh(), 0.01);
    }

    @Test
    void throwsWhenBuildingDoesNotExist() {
        assertThrows(BuildingNotFoundException.class, () -> buildingService.getBuildingProfile(9999L));
    }
}
