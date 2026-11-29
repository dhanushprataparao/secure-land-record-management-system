package com.slrms.service;

import com.slrms.dto.ReportFilterDTO;
import com.slrms.entity.AuditLog;
import com.slrms.entity.LandRecord;
import com.slrms.entity.TransferRequest;

import java.io.OutputStream;
import java.io.Writer;
import java.util.List;

public interface ReportService {

    List<LandRecord> getLandRecordsReport(ReportFilterDTO filter);

    List<TransferRequest> getTransfersReport(ReportFilterDTO filter);

    List<AuditLog> getOfficerActivityReport(ReportFilterDTO filter);

    List<Object[]> getDistrictDistributionReport();

    void exportCsv(ReportFilterDTO filter, Writer writer) throws Exception;

    void exportPdf(ReportFilterDTO filter, OutputStream outputStream) throws Exception;
}
