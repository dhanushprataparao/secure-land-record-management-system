package com.slrms.controller;

import com.slrms.dto.TransferRequestDTO;
import com.slrms.entity.*;
import com.slrms.repository.LandDocumentRepository;
import com.slrms.repository.UserRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.LandService;
import com.slrms.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;
    private final LandService landService;
    private final LandDocumentRepository landDocumentRepository;
    private final UserRepository userRepository;

    public TransferController(TransferService transferService,
                              LandService landService,
                              LandDocumentRepository landDocumentRepository,
                              UserRepository userRepository) {
        this.transferService = transferService;
        this.landService = landService;
        this.landDocumentRepository = landDocumentRepository;
        this.userRepository = userRepository;
    }

    private User resolveUser(Authentication authentication) {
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
     * List all transfer requests with status filter & pagination.
     */
    @GetMapping
    public String listTransfers(
            @RequestParam(value = "status", required = false) TransferStatus status,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        Page<TransferRequest> transfers = transferService.searchTransfers(
                status, keyword, PageRequest.of(page, size, Sort.by("id").descending()));

        model.addAttribute("transfers", transfers);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("transferStatuses", TransferStatus.values());
        model.addAttribute("pageTitle", "Ownership Transfer Requests");
        model.addAttribute("activeMenu", "transfers");

        return "transfer/list";
    }

    /**
     * Show form to initiate a new ownership transfer request.
     */
    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String showCreateForm(@RequestParam(value = "landId", required = false) String landId, Model model) {
        TransferRequestDTO dto = new TransferRequestDTO();
        if (landId != null && !landId.isBlank()) {
            dto.setLandId(landId);
            landService.findByLandId(landId).ifPresent(record -> {
                model.addAttribute("targetLand", record);
                model.addAttribute("hasPendingTransfer", transferService.hasActivePendingTransfer(record.getId()));
            });
        }

        model.addAttribute("transferDTO", dto);
        model.addAttribute("idTypes", IdType.values());
        model.addAttribute("pageTitle", "New Ownership Transfer Request");
        model.addAttribute("activeMenu", "create-transfer");

        return "transfer/create";
    }

    /**
     * Submit ownership transfer request.
     */
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String submitTransferRequest(
            @Valid @ModelAttribute("transferDTO") TransferRequestDTO dto,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validate transfer deed file upload
        if (dto.getTransferDeedFile() == null || dto.getTransferDeedFile().isEmpty()) {
            bindingResult.rejectValue("transferDeedFile", "error.transferDeedFile",
                    "Supporting transfer deed / mutation document is mandatory.");
        }

        // Validate target land parcel exists and is active
        LandRecord record = null;
        if (dto.getLandId() != null && !dto.getLandId().isBlank()) {
            record = landService.findByLandId(dto.getLandId()).orElse(null);
            if (record == null) {
                bindingResult.rejectValue("landId", "error.landId", "Land record not found with ID: " + dto.getLandId());
            } else if (record.getStatus() != RecordStatus.ACTIVE) {
                bindingResult.rejectValue("landId", "error.landId", "Land parcel is not ACTIVE. Current status: " + record.getStatus());
            } else if (transferService.hasActivePendingTransfer(record.getId())) {
                bindingResult.rejectValue("landId", "error.landId", "A transfer request is already pending for this parcel.");
            }
        }

        if (bindingResult.hasErrors()) {
            if (record != null) {
                model.addAttribute("targetLand", record);
            }
            model.addAttribute("idTypes", IdType.values());
            model.addAttribute("pageTitle", "New Ownership Transfer Request");
            model.addAttribute("activeMenu", "create-transfer");
            model.addAttribute("errorMessage", "Please correct the form errors before submitting.");
            return "transfer/create";
        }

        try {
            User officer = resolveUser(authentication);
            TransferRequest request = transferService.createTransferRequest(dto, officer);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transfer request " + request.getRequestNumber() + " submitted successfully with PENDING status.");
            return "redirect:/transfers/review/" + request.getId();
        } catch (IllegalStateException | IllegalArgumentException e) {
            if (record != null) model.addAttribute("targetLand", record);
            model.addAttribute("idTypes", IdType.values());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "New Ownership Transfer Request");
            model.addAttribute("activeMenu", "create-transfer");
            return "transfer/create";
        } catch (IOException e) {
            if (record != null) model.addAttribute("targetLand", record);
            model.addAttribute("idTypes", IdType.values());
            model.addAttribute("errorMessage", "File upload failed: " + e.getMessage());
            model.addAttribute("pageTitle", "New Ownership Transfer Request");
            model.addAttribute("activeMenu", "create-transfer");
            return "transfer/create";
        }
    }

    /**
     * Review transfer request (Approving Officer and Super Admin).
     */
    @GetMapping("/review/{id}")
    public String reviewTransfer(@PathVariable Long id, Authentication authentication, Model model) {
        TransferRequest request = transferService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transfer request not found: " + id));

        User currentUser = resolveUser(authentication);
        boolean isCreator = request.getRequestedBy().getId().equals(currentUser.getId());
        List<LandDocument> documents = landDocumentRepository.findByTransferRequestId(request.getId());

        model.addAttribute("transfer", request);
        model.addAttribute("documents", documents);
        model.addAttribute("isCreator", isCreator);
        model.addAttribute("pageTitle", "Review Transfer - " + request.getRequestNumber());
        model.addAttribute("activeMenu", "transfers");

        return "transfer/review";
    }

    /**
     * Approve transfer request.
     */
    @PostMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'APPROVING_OFFICER')")
    public String approveTransfer(
            @PathVariable Long id,
            @RequestParam(value = "remarks", required = false) String remarks,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User approver = resolveUser(authentication);
            TransferRequest approved = transferService.approveTransfer(id, remarks, approver);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Ownership transfer " + approved.getRequestNumber() + " APPROVED! Title has been legally transferred to " + approved.getNewOwner().getFullName() + ".");
            return "redirect:/transfers/review/" + id;
        } catch (SecurityException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/transfers/review/" + id;
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/transfers/review/" + id;
        }
    }

    /**
     * Reject transfer request.
     */
    @PostMapping("/reject/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'APPROVING_OFFICER')")
    public String rejectTransfer(
            @PathVariable Long id,
            @RequestParam("remarks") String remarks,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User approver = resolveUser(authentication);
            TransferRequest rejected = transferService.rejectTransfer(id, remarks, approver);
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Ownership transfer " + rejected.getRequestNumber() + " has been REJECTED. Legal ownership remains unchanged.");
            return "redirect:/transfers/review/" + id;
        } catch (SecurityException | IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/transfers/review/" + id;
        }
    }

    /**
     * Complete Ownership History for a specific land record.
     */
    @GetMapping("/history/{landId}")
    public String viewOwnershipHistory(@PathVariable String landId, Model model) {
        LandRecord record = landService.findByLandId(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + landId));

        List<OwnershipHistory> history = transferService.getOwnershipHistory(record.getId());

        model.addAttribute("record", record);
        model.addAttribute("history", history);
        model.addAttribute("pageTitle", "Ownership History - " + record.getLandId());
        model.addAttribute("activeMenu", "records");

        return "transfer/history";
    }
}
