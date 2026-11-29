package com.slrms.controller;

import com.slrms.dto.ReportFilterDTO;
import com.slrms.entity.LandType;
import com.slrms.repository.LandRecordRepository;
import com.slrms.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER', 'APPROVING_OFFICER')")
public class ReportController {

    private final ReportService reportService;
    private final LandRecordRepository landRecordRepository;

    public ReportController(ReportService reportService, LandRecordRepository landRecordRepository) {
        this.reportService = reportService;
        this.landRecordRepository = landRecordRepository;
    }

    @GetMapping
    public String viewReports(
            @ModelAttribute("filter") ReportFilterDTO filter,
            Model model) {

        if (filter.getReportType() == null || filter.getReportType().isBlank()) {
            filter.setReportType("LAND_REGISTRATIONS");
        }

        List<String> districts = landRecordRepository.findDistinctDistricts();
        model.addAttribute("districts", districts);
        model.addAttribute("landTypes", LandType.values());
        model.addAttribute("activeMenu", "reports");

        switch (filter.getReportType()) {
            case "TRANSFERS" -> model.addAttribute("transfers", reportService.getTransfersReport(filter));
            case "OFFICER_ACTIVITY" -> model.addAttribute("activityLogs", reportService.getOfficerActivityReport(filter));
            case "DISTRICT_DISTRIBUTION" -> model.addAttribute("districtStats", reportService.getDistrictDistributionReport());
            default -> model.addAttribute("landRecords", reportService.getLandRecordsReport(filter));
        }

        return "reports/index";
    }

    @GetMapping("/export/csv")
    public void exportCsv(
            @ModelAttribute("filter") ReportFilterDTO filter,
            HttpServletResponse response) throws Exception {

        if (filter.getReportType() == null || filter.getReportType().isBlank()) {
            filter.setReportType("LAND_REGISTRATIONS");
        }

        String filename = "SLRMS_Report_" + filter.getReportType() + "_" + LocalDate.now() + ".csv";
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        reportService.exportCsv(filter, response.getWriter());
    }

    @GetMapping("/export/pdf")
    public void exportPdf(
            @ModelAttribute("filter") ReportFilterDTO filter,
            HttpServletResponse response) throws Exception {

        if (filter.getReportType() == null || filter.getReportType().isBlank()) {
            filter.setReportType("LAND_REGISTRATIONS");
        }

        String filename = "SLRMS_Report_" + filter.getReportType() + "_" + LocalDate.now() + ".pdf";
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        reportService.exportPdf(filter, response.getOutputStream());
    }
}
