package com.slrms.controller;

import com.slrms.dto.LandEditDTO;
import com.slrms.entity.*;
import com.slrms.repository.LandDocumentRepository;
import com.slrms.repository.OwnershipHistoryRepository;
import com.slrms.repository.TransferRequestRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.LandService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/land")
public class LandRecordController {

    private final LandService landService;
    private final LandDocumentRepository landDocumentRepository;
    private final OwnershipHistoryRepository ownershipHistoryRepository;
    private final TransferRequestRepository transferRequestRepository;
    private final com.slrms.repository.UserRepository userRepository;

    public LandRecordController(LandService landService,
                                LandDocumentRepository landDocumentRepository,
                                OwnershipHistoryRepository ownershipHistoryRepository,
                                TransferRequestRepository transferRequestRepository,
                                com.slrms.repository.UserRepository userRepository) {
        this.landService = landService;
        this.landDocumentRepository = landDocumentRepository;
        this.ownershipHistoryRepository = ownershipHistoryRepository;
        this.transferRequestRepository = transferRequestRepository;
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

    /**
     * List all land records with search, filter, sorting, and pagination.
     */
    @GetMapping("/records")
    public String listRecords(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "district", required = false) String district,
            @RequestParam(value = "village", required = false) String village,
            @RequestParam(value = "landType", required = false) LandType landType,
            @RequestParam(value = "status", required = false) RecordStatus status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "id") String sortField,
            @RequestParam(value = "dir", defaultValue = "desc") String sortDir,
            Model model) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Page<LandRecord> records = landService.searchRecords(
                keyword, district, village, landType, status, PageRequest.of(page, size, sort));

        model.addAttribute("records", records);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDistrict", district);
        model.addAttribute("selectedVillage", village);
        model.addAttribute("selectedLandType", landType);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        model.addAttribute("landTypes", LandType.values());
        model.addAttribute("recordStatuses", RecordStatus.values());
        model.addAttribute("districts", landService.getDistinctDistricts());
        if (district != null && !district.isBlank()) {
            model.addAttribute("villages", landService.getDistinctVillages(district));
        }

        model.addAttribute("pageTitle", "Land Records Registry");
        model.addAttribute("activeMenu", "records");

        return "land/records";
    }

    /**
     * View complete details for a single land record.
     */
    @GetMapping("/view/{landId}")
    public String viewRecord(@PathVariable String landId, Model model) {
        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        List<LandDocument> documents = landDocumentRepository.findByLandRecordId(record.getId());
        List<OwnershipHistory> history = ownershipHistoryRepository.findByLandRecordIdOrderByTransferDateDesc(record.getId());
        boolean hasPendingTransfer = transferRequestRepository.existsByLandRecordIdAndStatusIn(
                record.getId(), List.of(TransferStatus.PENDING, TransferStatus.UNDER_REVIEW));

        model.addAttribute("record", record);
        model.addAttribute("documents", documents);
        model.addAttribute("history", history);
        model.addAttribute("hasPendingTransfer", hasPendingTransfer);
        model.addAttribute("pageTitle", "Land Record Details - " + record.getLandId());
        model.addAttribute("activeMenu", "records");

        return "land/view";
    }

    /**
     * Edit permitted information (description and public visibility).
     */
    @GetMapping("/edit/{landId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String showEditForm(@PathVariable String landId, Model model) {
        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        if (!model.containsAttribute("editDTO")) {
            model.addAttribute("editDTO", new LandEditDTO(record.getPropertyDescription(), record.isPublic()));
        }

        model.addAttribute("record", record);
        model.addAttribute("pageTitle", "Edit Land Information - " + record.getLandId());
        model.addAttribute("activeMenu", "records");

        return "land/edit";
    }

    /**
     * Process permitted information updates.
     */
    @PostMapping("/edit/{landId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String updatePermittedInfo(
            @PathVariable String landId,
            @Valid @ModelAttribute("editDTO") LandEditDTO editDTO,
            BindingResult bindingResult,
            org.springframework.security.core.Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        if (bindingResult.hasErrors()) {
            model.addAttribute("record", record);
            model.addAttribute("pageTitle", "Edit Land Information - " + record.getLandId());
            model.addAttribute("activeMenu", "records");
            return "land/edit";
        }

        User officer = resolveUser(authentication);
        landService.updatePermittedInfo(record.getId(), editDTO.getPropertyDescription(), editDTO.isPublic(), officer);

        redirectAttributes.addFlashAttribute("successMessage",
                "Land record " + record.getLandId() + " updated successfully.");
        return "redirect:/land/view/" + record.getLandId();
    }

    /**
     * Controlled deactivation process (Super Admin only).
     */
    @PostMapping("/deactivate/{landId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String deactivateLand(
            @PathVariable String landId,
            @RequestParam("reason") String reason,
            org.springframework.security.core.Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (reason == null || reason.trim().length() < 5) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "A valid deactivation justification reason (minimum 5 characters) is mandatory.");
            return "redirect:/land/view/" + landId;
        }

        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        User admin = resolveUser(authentication);
        landService.deactivateLand(record.getId(), reason.trim(), admin);

        redirectAttributes.addFlashAttribute("successMessage",
                "Land record " + record.getLandId() + " has been marked INACTIVE in the system registry.");
        return "redirect:/land/view/" + record.getLandId();
    }
}
