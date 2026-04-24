package com.yourproject.energyanalyzer.web;

import java.util.ArrayList;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.yourproject.energyanalyzer.BillingConfig;
import com.yourproject.energyanalyzer.Building;
import com.yourproject.energyanalyzer.service.BuildingService;
import com.yourproject.energyanalyzer.service.InvalidBillingConfigurationException;
import com.yourproject.energyanalyzer.service.dto.ApplianceInput;
import com.yourproject.energyanalyzer.service.dto.BuildingProfileInput;
import com.yourproject.energyanalyzer.service.dto.SolarPanelInput;

@Controller
public class DashboardController {
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    private final BuildingService buildingService;

    public DashboardController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) Long editId, Model model) {
        logger.debug("Rendering dashboard. editId={}", editId);
        BuildingProfileForm buildingForm = editId == null ? new BuildingProfileForm() : toForm(buildingService.getBuildingProfile(editId));
        populateDashboard(model, buildingForm, new BillingSettingsForm(), editId);
        return "dashboard";
    }

    @GetMapping("/buildings/{id}")
    public String buildingDetails(@PathVariable Long id, Model model) {
        logger.debug("Rendering building detail view for id={}.", id);
        populateDashboard(model, new BuildingProfileForm(), new BillingSettingsForm(), id);
        return "dashboard";
    }

    @PostMapping("/buildings")
    public String createBuilding(
        @Valid @ModelAttribute("buildingForm") BuildingProfileForm buildingForm,
        BindingResult bindingResult,
        @ModelAttribute("billingForm") BillingSettingsForm billingForm,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        buildingForm.ensureMinimumRows();
        validateEnergyRows(buildingForm, bindingResult);
        if (bindingResult.hasErrors()) {
            populateDashboard(model, buildingForm, billingForm, buildingForm.getId());
            return "dashboard";
        }

        Building savedBuilding = buildingForm.getId() == null
            ? buildingService.createBuildingProfile(toInput(buildingForm))
            : buildingService.updateBuildingProfile(buildingForm.getId(), toInput(buildingForm));
        logger.info("Persisted building profile '{}' with id={}.", savedBuilding.getName(), savedBuilding.getId());

        redirectAttributes.addFlashAttribute(
            "successMessage",
            buildingForm.getId() == null ? "Building profile saved successfully." : "Building profile updated successfully."
        );
        return "redirect:/buildings/" + savedBuilding.getId();
    }

    @PostMapping("/buildings/{id}/billing-preview")
    public String previewBilling(
        @PathVariable Long id,
        @ModelAttribute("buildingForm") BuildingProfileForm buildingForm,
        @Valid @ModelAttribute("billingForm") BillingSettingsForm billingForm,
        BindingResult bindingResult,
        Model model
    ) {
        logger.debug("Previewing billing for building id={}.", id);
        populateDashboard(model, buildingForm, billingForm, null);
        if (bindingResult.hasErrors()) {
            return "dashboard";
        }
        model.addAttribute("selectedBuilding", buildingService.getDashboardView(id, toBillingConfig(billingForm)));
        return "dashboard";
    }

    @PostMapping("/buildings/{id}/delete")
    public String deleteBuilding(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("Deleting building profile id={}.", id);
        buildingService.deleteBuildingProfile(id);
        redirectAttributes.addFlashAttribute("successMessage", "Building profile deleted successfully.");
        return "redirect:/";
    }

    private void populateDashboard(Model model, BuildingProfileForm buildingForm, BillingSettingsForm billingForm, Long selectedBuildingId) {
        buildingForm.ensureMinimumRows();
        model.addAttribute("buildingForm", buildingForm);
        model.addAttribute("billingForm", billingForm);
        model.addAttribute("buildingSummaries", buildingService.getBuildingSummaries());
        if (selectedBuildingId != null) {
            model.addAttribute("selectedBuilding", buildingService.getDashboardView(selectedBuildingId, toBillingConfig(billingForm)));
        }
    }

    private BuildingProfileInput toInput(BuildingProfileForm form) {
        return new BuildingProfileInput(
            form.getName(),
            form.getAppliances().stream()
                .filter(appliance -> !appliance.getName().isBlank())
                .map(appliance -> new ApplianceInput(
                    appliance.getName(),
                    appliance.getWattage(),
                    appliance.getDailyUsageHours()))
                .toList(),
            form.getSolarPanels().stream()
                .filter(solarPanel -> !solarPanel.getName().isBlank())
                .map(solarPanel -> new SolarPanelInput(
                    solarPanel.getName(),
                    solarPanel.getNumberOfPanels(),
                    solarPanel.getWattagePerPanel(),
                    solarPanel.getEffectiveSunlightHours()))
                .toList()
        );
    }

    private void validateEnergyRows(BuildingProfileForm form, BindingResult bindingResult) {
        validateApplianceRows(form, bindingResult);
        validateSolarRows(form, bindingResult);

        boolean hasAppliance = form.getAppliances().stream()
            .anyMatch(appliance -> !appliance.getName().isBlank());
        boolean hasSolar = form.getSolarPanels().stream()
            .anyMatch(solarPanel -> !solarPanel.getName().isBlank());

        if (!hasAppliance && !hasSolar) {
            bindingResult.reject("energySources.required", "Add at least one appliance or one solar panel group before saving the building profile.");
        }
    }

    private void validateApplianceRows(BuildingProfileForm form, BindingResult bindingResult) {
        IntStream.range(0, form.getAppliances().size()).forEach(index -> {
            ApplianceForm appliance = form.getAppliances().get(index);
            boolean rowBlank = appliance.getName().isBlank() && appliance.getWattage() <= 0 && appliance.getDailyUsageHours() <= 0;
            if (rowBlank) {
                return;
            }

            String prefix = "appliances[" + index + "]";
            if (appliance.getName().isBlank()) {
                bindingResult.rejectValue(prefix + ".name", "appliance.name.required", "Enter an appliance name for this row.");
            }
            if (appliance.getWattage() <= 0) {
                bindingResult.rejectValue(prefix + ".wattage", "appliance.wattage.invalid", "Wattage must be greater than 0.");
            }
            if (appliance.getDailyUsageHours() < 0) {
                bindingResult.rejectValue(prefix + ".dailyUsageHours", "appliance.hours.invalid", "Daily usage hours cannot be negative.");
            }
        });
    }

    private void validateSolarRows(BuildingProfileForm form, BindingResult bindingResult) {
        IntStream.range(0, form.getSolarPanels().size()).forEach(index -> {
            SolarPanelForm solarPanel = form.getSolarPanels().get(index);
            boolean rowBlank = solarPanel.getName().isBlank()
                && solarPanel.getNumberOfPanels() <= 0
                && solarPanel.getWattagePerPanel() <= 0;
            if (rowBlank) {
                return;
            }

            String prefix = "solarPanels[" + index + "]";
            if (solarPanel.getName().isBlank()) {
                bindingResult.rejectValue(prefix + ".name", "solar.name.required", "Enter a solar group name for this row.");
            }
            if (solarPanel.getNumberOfPanels() <= 0) {
                bindingResult.rejectValue(prefix + ".numberOfPanels", "solar.panels.invalid", "Panel count must be at least 1.");
            }
            if (solarPanel.getWattagePerPanel() <= 0) {
                bindingResult.rejectValue(prefix + ".wattagePerPanel", "solar.wattage.invalid", "Panel wattage must be greater than 0.");
            }
            if (solarPanel.getEffectiveSunlightHours() < 0) {
                bindingResult.rejectValue(prefix + ".effectiveSunlightHours", "solar.sunlight.invalid", "Sunlight hours cannot be negative.");
            }
        });
    }

    private BillingConfig toBillingConfig(BillingSettingsForm form) {
        if (form.getTier2Threshold() < form.getTier1Threshold()) {
            throw new InvalidBillingConfigurationException("Tier 2 threshold must be greater than or equal to tier 1 threshold.");
        }
        return new BillingConfig(
            form.getTier1Threshold(),
            form.getTier1Rate(),
            form.getTier2Threshold(),
            form.getTier2Rate(),
            form.getTier3Rate()
        );
    }

    private BuildingProfileForm toForm(Building building) {
        BuildingProfileForm form = new BuildingProfileForm();
        form.setId(building.getId());
        form.setName(building.getName());
        form.setAppliances(building.getAppliances().stream()
            .map(appliance -> {
                ApplianceForm applianceForm = new ApplianceForm();
                applianceForm.setName(appliance.getName());
                applianceForm.setWattage(appliance.getWattage());
                applianceForm.setDailyUsageHours(appliance.getDailyUsageHours());
                return applianceForm;
            })
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
        form.setSolarPanels(building.getSolarPanels().stream()
            .map(solarPanel -> {
                SolarPanelForm solarPanelForm = new SolarPanelForm();
                solarPanelForm.setName(solarPanel.getName());
                solarPanelForm.setNumberOfPanels(solarPanel.getNumberOfPanels());
                solarPanelForm.setWattagePerPanel(solarPanel.getWattagePerPanel());
                solarPanelForm.setEffectiveSunlightHours(solarPanel.getEffectiveSunlightHours());
                return solarPanelForm;
            })
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
        form.ensureMinimumRows();
        return form;
    }
}
