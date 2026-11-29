package com.slrms.controller;

import com.slrms.dto.AdminDashboardDTO;
import com.slrms.dto.ApprovalDashboardDTO;
import com.slrms.dto.OfficerDashboardDTO;
import com.slrms.entity.TransferRequest;
import com.slrms.entity.TransferStatus;
import com.slrms.entity.User;
import com.slrms.repository.TransferRequestRepository;
import com.slrms.repository.UserRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final TransferRequestRepository transferRequestRepository;
    private final UserRepository userRepository;

    public DashboardController(DashboardService dashboardService,
                               TransferRequestRepository transferRequestRepository,
                               UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.transferRequestRepository = transferRequestRepository;
        this.userRepository = userRepository;
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getUser();
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    /**
     * Super Admin Dashboard: Dynamic aggregate statistics and Chart.js telemetry.
     */
    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String adminDashboard(Model model) {
        AdminDashboardDTO stats = dashboardService.getAdminDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("activeMenu", "dashboard");
        return "admin/dashboard";
    }

    /**
     * Land Officer Dashboard: Operational metrics, personal activity, and shortcuts.
     */
    @GetMapping("/officer/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String officerDashboard(Authentication authentication, Model model) {
        User officer = resolveUser(authentication);
        OfficerDashboardDTO stats = dashboardService.getOfficerDashboardStats(officer);
        model.addAttribute("stats", stats);
        model.addAttribute("activeMenu", "officer-dashboard");
        return "officer/dashboard";
    }

    /**
     * Approving Officer Dashboard: Pending queue summary and recent approval history.
     */
    @GetMapping("/approvals/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'APPROVING_OFFICER')")
    public String approvalDashboard(Model model) {
        ApprovalDashboardDTO stats = dashboardService.getApprovalDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("activeMenu", "approval-dashboard");
        return "approvals/dashboard";
    }

    /**
     * Pending Approvals Queue: Direct access to action pending ownership transfers.
     */
    @GetMapping("/approvals/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'APPROVING_OFFICER')")
    public String pendingApprovals(Model model) {
        List<TransferRequest> pendingList = transferRequestRepository.findByStatusOrderByRequestDateAsc(TransferStatus.PENDING);
        model.addAttribute("pendingList", pendingList);
        model.addAttribute("activeMenu", "pending-approvals");
        return "approvals/pending";
    }
}
