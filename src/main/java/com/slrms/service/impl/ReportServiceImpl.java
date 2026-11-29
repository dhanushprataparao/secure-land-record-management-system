package com.slrms.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import com.slrms.dto.ReportFilterDTO;
import com.slrms.entity.*;
import com.slrms.repository.AuditLogRepository;
import com.slrms.repository.LandRecordRepository;
import com.slrms.repository.TransferRequestRepository;
import com.slrms.service.ReportService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.OutputStream;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final LandRecordRepository landRecordRepository;
    private final TransferRequestRepository transferRequestRepository;
    private final AuditLogRepository auditLogRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ReportServiceImpl(LandRecordRepository landRecordRepository,
                             TransferRequestRepository transferRequestRepository,
                             AuditLogRepository auditLogRepository) {
        this.landRecordRepository = landRecordRepository;
        this.transferRequestRepository = transferRequestRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public List<LandRecord> getLandRecordsReport(ReportFilterDTO filter) {
        RecordStatus statusEnum = null;
        if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
            try {
                statusEnum = RecordStatus.valueOf(filter.getStatus().trim());
            } catch (IllegalArgumentException ignored) {}
        }

        return landRecordRepository.findRecordsForReport(
                filter.getStartDate(),
                filter.getEndDate(),
                filter.getDistrict(),
                filter.getLandType(),
                statusEnum
        );
    }

    @Override
    public List<TransferRequest> getTransfersReport(ReportFilterDTO filter) {
        LocalDateTime startDt = filter.getStartDate() != null ? filter.getStartDate().atStartOfDay() : null;
        LocalDateTime endDt = filter.getEndDate() != null ? filter.getEndDate().atTime(23, 59, 59) : null;

        TransferStatus statusEnum = null;
        if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
            try {
                statusEnum = TransferStatus.valueOf(filter.getStatus().trim());
            } catch (IllegalArgumentException ignored) {}
        }

        return transferRequestRepository.findTransfersForReport(startDt, endDt, statusEnum);
    }

    @Override
    public List<AuditLog> getOfficerActivityReport(ReportFilterDTO filter) {
        LocalDateTime startDt = filter.getStartDate() != null ? filter.getStartDate().atStartOfDay() : null;
        LocalDateTime endDt = filter.getEndDate() != null ? filter.getEndDate().atTime(23, 59, 59) : null;

        return auditLogRepository.searchLogs(
                filter.getStatus() != null && !filter.getStatus().isBlank() ? filter.getStatus().trim() : null,
                null,
                null,
                startDt,
                endDt,
                PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).getContent();
    }

    @Override
    public List<Object[]> getDistrictDistributionReport() {
        return landRecordRepository.countRecordsByDistrict();
    }

    @Override
    public void exportCsv(ReportFilterDTO filter, Writer writer) throws Exception {
        CSVWriter csvWriter = new CSVWriter(writer);
        String reportType = filter.getReportType() != null ? filter.getReportType() : "LAND_REGISTRATIONS";

        switch (reportType) {
            case "TRANSFERS" -> {
                csvWriter.writeNext(new String[]{
                        "Request Number", "Land ID", "Current Owner", "New Owner",
                        "Requested By", "Status", "Request Date", "Reviewed By", "Review Date"
                });
                List<TransferRequest> transfers = getTransfersReport(filter);
                for (TransferRequest tr : transfers) {
                    csvWriter.writeNext(new String[]{
                            tr.getRequestNumber(),
                            tr.getLandRecord() != null ? tr.getLandRecord().getLandId() : "N/A",
                            tr.getCurrentOwner() != null ? tr.getCurrentOwner().getFullName() : "N/A",
                            tr.getNewOwner() != null ? tr.getNewOwner().getFullName() : "N/A",
                            tr.getRequestedBy() != null ? tr.getRequestedBy().getFullName() : "N/A",
                            tr.getStatus() != null ? tr.getStatus().name() : "N/A",
                            tr.getRequestDate() != null ? tr.getRequestDate().format(DATETIME_FMT) : "N/A",
                            tr.getReviewedBy() != null ? tr.getReviewedBy().getFullName() : "N/A",
                            tr.getReviewDate() != null ? tr.getReviewDate().format(DATETIME_FMT) : "N/A"
                    });
                }
            }
            case "OFFICER_ACTIVITY" -> {
                csvWriter.writeNext(new String[]{
                        "Timestamp", "Username", "User Role", "Action", "Entity Type", "Entity ID", "IP Address", "Description"
                });
                List<AuditLog> logs = getOfficerActivityReport(filter);
                for (AuditLog log : logs) {
                    csvWriter.writeNext(new String[]{
                            log.getCreatedAt() != null ? log.getCreatedAt().format(DATETIME_FMT) : "N/A",
                            log.getUsername(),
                            log.getUserRole(),
                            log.getAction(),
                            log.getEntityType(),
                            log.getEntityId(),
                            log.getIpAddress(),
                            log.getDescription()
                    });
                }
            }
            case "DISTRICT_DISTRIBUTION" -> {
                csvWriter.writeNext(new String[]{"District", "Total Records"});
                List<Object[]> rows = getDistrictDistributionReport();
                for (Object[] row : rows) {
                    csvWriter.writeNext(new String[]{
                            (String) row[0],
                            String.valueOf(((Number) row[1]).longValue())
                    });
                }
            }
            default -> { // LAND_REGISTRATIONS
                csvWriter.writeNext(new String[]{
                        "Land ID", "Survey No", "Subdivision", "District", "Mandal", "Village",
                        "Land Type", "Total Area", "Area Unit", "Owner Name", "Status", "Registration Date"
                });
                List<LandRecord> records = getLandRecordsReport(filter);
                for (LandRecord lr : records) {
                    csvWriter.writeNext(new String[]{
                            lr.getLandId(),
                            lr.getSurveyNumber(),
                            lr.getSubdivisionNumber() != null ? lr.getSubdivisionNumber() : "",
                            lr.getDistrict(),
                            lr.getMandal(),
                            lr.getVillage(),
                            lr.getLandType() != null ? lr.getLandType().name() : "",
                            lr.getTotalArea() != null ? lr.getTotalArea().toString() : "",
                            lr.getAreaUnit() != null ? lr.getAreaUnit().name() : "",
                            lr.getCurrentOwner() != null ? lr.getCurrentOwner().getFullName() : "N/A",
                            lr.getStatus() != null ? lr.getStatus().name() : "",
                            lr.getRegistrationDate() != null ? lr.getRegistrationDate().format(DATE_FMT) : ""
                    });
                }
            }
        }
        csvWriter.flush();
    }

    @Override
    public void exportPdf(ReportFilterDTO filter, OutputStream outputStream) throws Exception {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(26, 54, 93));
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(43, 108, 176));
        Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.DARK_GRAY);
        Font thFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
        Font tdFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

        String reportType = filter.getReportType() != null ? filter.getReportType() : "LAND_REGISTRATIONS";
        String reportTitle = switch (reportType) {
            case "TRANSFERS" -> "Ownership Transfer Report";
            case "OFFICER_ACTIVITY" -> "Officer System Activity Report";
            case "DISTRICT_DISTRIBUTION" -> "District-wise Land Distribution Report";
            default -> "Land Registration Report";
        };

        Paragraph title = new Paragraph("SECURE LAND RECORD MANAGEMENT SYSTEM (SLRMS)", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph sub = new Paragraph(reportTitle, subtitleFont);
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(4);
        document.add(sub);

        Paragraph meta = new Paragraph("Generated on: " + LocalDateTime.now().format(DATETIME_FMT) +
                " | Filter: [District=" + (filter.getDistrict() != null ? filter.getDistrict() : "All") +
                ", Type=" + (filter.getLandType() != null ? filter.getLandType().name() : "All") +
                ", Status=" + (filter.getStatus() != null ? filter.getStatus() : "All") + "]", metaFont);
        meta.setAlignment(Element.ALIGN_CENTER);
        meta.setSpacingAfter(12);
        document.add(meta);

        Color headerBg = new Color(26, 54, 93);
        Color altRowBg = new Color(248, 249, 250);

        switch (reportType) {
            case "TRANSFERS" -> {
                String[] headers = {"Request No", "Land ID", "Current Owner", "New Owner", "Requested By", "Status", "Request Date", "Review Date"};
                float[] widths = {15f, 15f, 16f, 16f, 12f, 10f, 14f, 14f};
                PdfPTable table = new PdfPTable(widths);
                table.setWidthPercentage(100);

                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, thFont));
                    cell.setBackgroundColor(headerBg);
                    cell.setPadding(5);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                }

                List<TransferRequest> list = getTransfersReport(filter);
                boolean alt = false;
                for (TransferRequest tr : list) {
                    Color bg = alt ? altRowBg : Color.WHITE;
                    table.addCell(createCell(tr.getRequestNumber(), tdFont, bg));
                    table.addCell(createCell(tr.getLandRecord() != null ? tr.getLandRecord().getLandId() : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getCurrentOwner() != null ? tr.getCurrentOwner().getFullName() : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getNewOwner() != null ? tr.getNewOwner().getFullName() : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getRequestedBy() != null ? tr.getRequestedBy().getFullName() : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getStatus() != null ? tr.getStatus().name() : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getRequestDate() != null ? tr.getRequestDate().format(DATE_FMT) : "N/A", tdFont, bg));
                    table.addCell(createCell(tr.getReviewDate() != null ? tr.getReviewDate().format(DATE_FMT) : "N/A", tdFont, bg));
                    alt = !alt;
                }
                document.add(table);
            }
            case "OFFICER_ACTIVITY" -> {
                String[] headers = {"Timestamp", "Officer", "Role", "Action", "Entity", "Entity ID", "IP Address", "Details"};
                float[] widths = {14f, 12f, 12f, 14f, 12f, 12f, 12f, 24f};
                PdfPTable table = new PdfPTable(widths);
                table.setWidthPercentage(100);

                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, thFont));
                    cell.setBackgroundColor(headerBg);
                    cell.setPadding(5);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                }

                List<AuditLog> list = getOfficerActivityReport(filter);
                boolean alt = false;
                for (AuditLog log : list) {
                    Color bg = alt ? altRowBg : Color.WHITE;
                    table.addCell(createCell(log.getCreatedAt() != null ? log.getCreatedAt().format(DATETIME_FMT) : "N/A", tdFont, bg));
                    table.addCell(createCell(log.getUsername(), tdFont, bg));
                    table.addCell(createCell(log.getUserRole(), tdFont, bg));
                    table.addCell(createCell(log.getAction(), tdFont, bg));
                    table.addCell(createCell(log.getEntityType(), tdFont, bg));
                    table.addCell(createCell(log.getEntityId(), tdFont, bg));
                    table.addCell(createCell(log.getIpAddress(), tdFont, bg));
                    table.addCell(createCell(log.getDescription(), tdFont, bg));
                    alt = !alt;
                }
                document.add(table);
            }
            case "DISTRICT_DISTRIBUTION" -> {
                String[] headers = {"District Name", "Total Registered Land Parcels"};
                float[] widths = {60f, 40f};
                PdfPTable table = new PdfPTable(widths);
                table.setWidthPercentage(80);
                table.setHorizontalAlignment(Element.ALIGN_CENTER);

                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, thFont));
                    cell.setBackgroundColor(headerBg);
                    cell.setPadding(6);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                }

                List<Object[]> rows = getDistrictDistributionReport();
                boolean alt = false;
                for (Object[] r : rows) {
                    Color bg = alt ? altRowBg : Color.WHITE;
                    table.addCell(createCell((String) r[0], tdFont, bg));
                    table.addCell(createCell(String.valueOf(((Number) r[1]).longValue()), tdFont, bg));
                    alt = !alt;
                }
                document.add(table);
            }
            default -> { // LAND_REGISTRATIONS
                String[] headers = {"Land ID", "Survey No", "District", "Mandal", "Village", "Type", "Area", "Owner", "Status", "Reg Date"};
                float[] widths = {12f, 10f, 10f, 10f, 10f, 10f, 10f, 14f, 8f, 10f};
                PdfPTable table = new PdfPTable(widths);
                table.setWidthPercentage(100);

                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, thFont));
                    cell.setBackgroundColor(headerBg);
                    cell.setPadding(5);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                }

                List<LandRecord> list = getLandRecordsReport(filter);
                boolean alt = false;
                for (LandRecord lr : list) {
                    Color bg = alt ? altRowBg : Color.WHITE;
                    table.addCell(createCell(lr.getLandId(), tdFont, bg));
                    table.addCell(createCell(lr.getSurveyNumber(), tdFont, bg));
                    table.addCell(createCell(lr.getDistrict(), tdFont, bg));
                    table.addCell(createCell(lr.getMandal(), tdFont, bg));
                    table.addCell(createCell(lr.getVillage(), tdFont, bg));
                    table.addCell(createCell(lr.getLandType() != null ? lr.getLandType().name() : "", tdFont, bg));
                    table.addCell(createCell(lr.getTotalArea() + " " + (lr.getAreaUnit() != null ? lr.getAreaUnit().name() : ""), tdFont, bg));
                    table.addCell(createCell(lr.getCurrentOwner() != null ? lr.getCurrentOwner().getFullName() : "N/A", tdFont, bg));
                    table.addCell(createCell(lr.getStatus() != null ? lr.getStatus().name() : "", tdFont, bg));
                    table.addCell(createCell(lr.getRegistrationDate() != null ? lr.getRegistrationDate().format(DATE_FMT) : "", tdFont, bg));
                    alt = !alt;
                }
                document.add(table);
            }
        }

        Paragraph footer = new Paragraph("\nOfficial Record - Government Cadastral & Land Records Registry\nThis document is electronically generated and contains tamper-evident data verified through SLRMS.", metaFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    private PdfPCell createCell(String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(4);
        cell.setBorderColor(new Color(220, 224, 230));
        return cell;
    }
}
