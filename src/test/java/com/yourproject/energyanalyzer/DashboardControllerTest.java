package com.yourproject.energyanalyzer;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.hamcrest.Matcher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.dto.BuildingDashboardView;
import com.yourproject.energyanalyzer.service.dto.BuildingSummaryView;
import com.yourproject.energyanalyzer.service.dto.InsightView;
import com.yourproject.energyanalyzer.web.DashboardController;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BuildingService buildingService;

    @Test
    void loadsDashboardPage() throws Exception {
        when(buildingService.getBuildingSummaries()).thenReturn(List.of(new BuildingSummaryView(1L, "Green Tower", 2, 1, 15.0, 26.4, -11.4)));
        @SuppressWarnings("unchecked")
        Matcher<Object> buildingSummaryMatcher = (Matcher<Object>) (Matcher<?>) hasSize(1);

        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("buildingForm"))
            .andExpect(model().attributeExists("billingForm"))
            .andExpect(model().attribute("buildingSummaries", buildingSummaryMatcher));
    }

    @Test
    void loadsDashboardInEditMode() throws Exception {
        Building building = new Building("Green Tower");
        building.addAppliance(new Appliance("HVAC", 1500, 8));
        building.addSolarPanel(new SolarPanel("Roof Array", 12, 400, 5.5));

        when(buildingService.getBuildingSummaries()).thenReturn(List.of());
        when(buildingService.getBuildingProfile(5L)).thenReturn(building);
        when(buildingService.getDashboardView(eq(5L), any())).thenReturn(new BuildingDashboardView(
            5L,
            "Green Tower",
            List.of(),
            List.of(),
            12.0,
            8.5,
            3.5,
            360.0,
            255.0,
            41.25,
            70.83,
            209.10,
            "Net grid importer",
            List.of(new InsightView("Efficiency", "Insight"))
        ));

        mockMvc.perform(get("/").param("editId", "5"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("buildingForm"))
            .andExpect(model().attributeExists("selectedBuilding"));
    }

    @Test
    void createsBuildingAndRedirectsToDetailPage() throws Exception {
        Building building = new Building("Green Tower");
        building.addAppliance(new Appliance("HVAC", 1500, 8));
        when(buildingService.createBuildingProfile(any())).thenReturn(building);

        mockMvc.perform(post("/buildings")
                .param("name", "Green Tower")
                .param("appliances[0].name", "HVAC")
                .param("appliances[0].wattage", "1500")
                .param("appliances[0].dailyUsageHours", "8")
                .param("solarPanels[0].name", "Roof Array")
                .param("solarPanels[0].numberOfPanels", "12")
                .param("solarPanels[0].wattagePerPanel", "400")
                .param("solarPanels[0].effectiveSunlightHours", "5.5"))
            .andExpect(status().is3xxRedirection());

        verify(buildingService).createBuildingProfile(any());
    }

    @Test
    void returnsFormErrorsForPartiallyFilledApplianceRow() throws Exception {
        when(buildingService.getBuildingSummaries()).thenReturn(List.of());

        mockMvc.perform(post("/buildings")
                .param("name", "Green Tower")
                .param("appliances[0].name", "")
                .param("appliances[0].wattage", "1500")
                .param("appliances[0].dailyUsageHours", "8"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeHasFieldErrors("buildingForm", "appliances[0].name"));
    }

    @Test
    void updatesBuildingAndRedirectsToDetailPage() throws Exception {
        Building building = new Building("Green Tower Updated");
        when(buildingService.updateBuildingProfile(eq(9L), any())).thenReturn(building);

        mockMvc.perform(post("/buildings")
                .param("id", "9")
                .param("name", "Green Tower Updated")
                .param("appliances[0].name", "HVAC")
                .param("appliances[0].wattage", "1400")
                .param("appliances[0].dailyUsageHours", "7")
                .param("solarPanels[0].name", "Roof Array")
                .param("solarPanels[0].numberOfPanels", "10")
                .param("solarPanels[0].wattagePerPanel", "420")
                .param("solarPanels[0].effectiveSunlightHours", "5.0"))
            .andExpect(status().is3xxRedirection());

        verify(buildingService).updateBuildingProfile(eq(9L), any());
    }

    @Test
    void showsSelectedBuildingDetails() throws Exception {
        when(buildingService.getBuildingSummaries()).thenReturn(List.of());
        when(buildingService.getDashboardView(eq(7L), any())).thenReturn(new BuildingDashboardView(
            7L,
            "Research Hub",
            List.of(),
            List.of(),
            12.0,
            8.5,
            3.5,
            360.0,
            255.0,
            41.25,
            70.83,
            209.10,
            "Net grid importer",
            List.of(new InsightView("Efficiency", "Insight"))
        ));

        mockMvc.perform(get("/buildings/7"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("selectedBuilding"));
    }

    @Test
    void recalculatesBillingPreviewForSelectedBuilding() throws Exception {
        when(buildingService.getBuildingSummaries()).thenReturn(List.of());
        when(buildingService.getDashboardView(eq(7L), any())).thenReturn(new BuildingDashboardView(
            7L,
            "Research Hub",
            List.of(),
            List.of(),
            12.0,
            8.5,
            3.5,
            360.0,
            255.0,
            41.25,
            70.83,
            209.10,
            "Net grid importer",
            List.of(new InsightView("Efficiency", "Insight"))
        ));

        mockMvc.perform(post("/buildings/7/billing-preview")
                .param("tier1Threshold", "100")
                .param("tier1Rate", "0.10")
                .param("tier2Threshold", "300")
                .param("tier2Rate", "0.15")
                .param("tier3Rate", "0.20"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("selectedBuilding"));

        verify(buildingService).getDashboardView(eq(7L), any());
    }

    @Test
    void returnsBadRequestWhenBillingThresholdsAreInvalid() throws Exception {
        when(buildingService.getBuildingSummaries()).thenReturn(List.of());

        mockMvc.perform(post("/buildings/7/billing-preview")
                .param("tier1Threshold", "300")
                .param("tier1Rate", "0.10")
                .param("tier2Threshold", "100")
                .param("tier2Rate", "0.15")
                .param("tier3Rate", "0.20"))
            .andExpect(status().isBadRequest())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    void deletesBuildingAndRedirectsHome() throws Exception {
        mockMvc.perform(post("/buildings/4/delete"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));

        verify(buildingService).deleteBuildingProfile(4L);
    }
}
