package com.slrms.controller;

import com.slrms.dto.LandRegistrationDTO;
import com.slrms.entity.AreaUnit;
import com.slrms.entity.IdType;
import com.slrms.entity.LandRecord;
import com.slrms.entity.LandType;
import com.slrms.entity.User;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.LandService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/land")
public class LandRegistrationController {

    private final LandService landService;
    private final com.slrms.repository.UserRepository userRepository;

    public LandRegistrationController(LandService landService, com.slrms.repository.UserRepository userRepository) {
        this.landService = landService;
        this.userRepository = userRepository;
    }

    private User resolveUser(org.springframework.security.core.Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Authentication context is missing.");
        }
        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getUser();
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + authentication.getName()));
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("landDTO")) {
            model.addAttribute("landDTO", new LandRegistrationDTO());
        }
        populateFormReferenceData(model);
        model.addAttribute("pageTitle", "Register New Land Record");
        model.addAttribute("activeMenu", "register");
        return "land/register";
    }

    @PostMapping("/register")
    public String registerLand(@Valid @ModelAttribute("landDTO") LandRegistrationDTO dto,
                               BindingResult bindingResult,
                               org.springframework.security.core.Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        // Check if deed file was provided (required for new land registration)
        if (dto.getDeedFile() == null || dto.getDeedFile().isEmpty()) {
            bindingResult.rejectValue("deedFile", "error.deedFile", "Registered Land Deed document is mandatory.");
        }

        // Check survey duplicate
        if (!bindingResult.hasFieldErrors("surveyNumber") && !bindingResult.hasFieldErrors("subdivisionNumber")
                && !bindingResult.hasFieldErrors("village") && !bindingResult.hasFieldErrors("mandal")
                && !bindingResult.hasFieldErrors("district")) {
            if (landService.isSurveyNumberDuplicate(dto.getSurveyNumber(), dto.getSubdivisionNumber(),
                    dto.getVillage(), dto.getMandal(), dto.getDistrict())) {
                bindingResult.rejectValue("surveyNumber", "error.surveyNumber",
                        "Survey No. " + dto.getSurveyNumber() + "/" + dto.getSubdivisionNumber() +
                        " already exists in " + dto.getVillage() + ", " + dto.getDistrict() + ".");
            }
        }

        if (bindingResult.hasErrors()) {
            populateFormReferenceData(model);
            model.addAttribute("pageTitle", "Register New Land Record");
            model.addAttribute("activeMenu", "register");
            model.addAttribute("errorMessage", "Please correct the errors in the form before submitting.");
            return "land/register";
        }

        try {
            User officer = resolveUser(authentication);
            LandRecord savedRecord = landService.registerLand(dto, officer);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Land parcel successfully registered! Assigned Land ID: " + savedRecord.getLandId());
            return "redirect:/land/registration-success/" + savedRecord.getLandId();
        } catch (IllegalArgumentException e) {
            populateFormReferenceData(model);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Register New Land Record");
            model.addAttribute("activeMenu", "register");
            return "land/register";
        } catch (IOException e) {
            populateFormReferenceData(model);
            model.addAttribute("errorMessage", "File storage failed: " + e.getMessage());
            model.addAttribute("pageTitle", "Register New Land Record");
            model.addAttribute("activeMenu", "register");
            return "land/register";
        }
    }

    @GetMapping("/registration-success/{landId}")
    public String registrationSuccess(@PathVariable String landId, Model model) {
        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        model.addAttribute("record", record);
        model.addAttribute("pageTitle", "Registration Confirmation - " + record.getLandId());
        model.addAttribute("activeMenu", "register");
        return "land/registration-success";
    }

    private void populateFormReferenceData(Model model) {
        model.addAttribute("landTypes", LandType.values());
        model.addAttribute("areaUnits", AreaUnit.values());
        model.addAttribute("idTypes", IdType.values());
        model.addAttribute("districts", landService.getDistinctDistricts());
    }
}
