package com.slrms.service;

import com.slrms.dto.AdminDashboardDTO;
import com.slrms.dto.ApprovalDashboardDTO;
import com.slrms.dto.OfficerDashboardDTO;
import com.slrms.entity.User;

public interface DashboardService {

    AdminDashboardDTO getAdminDashboardStats();

    OfficerDashboardDTO getOfficerDashboardStats(User officer);

    ApprovalDashboardDTO getApprovalDashboardStats();
}
