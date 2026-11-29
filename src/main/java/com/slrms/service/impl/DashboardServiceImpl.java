package com.slrms.service.impl;

import com.slrms.dto.AdminDashboardDTO;
import com.slrms.dto.ApprovalDashboardDTO;
import com.slrms.dto.OfficerDashboardDTO;
import com.slrms.entity.TransferStatus;
import com.slrms.entity.User;
import com.slrms.repository.LandOwnerRepository;
import com.slrms.repository.LandRecordRepository;
import com.slrms.repository.TransferRequestRepository;
import com.slrms.repository.UserRepository;
import com.slrms.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final LandRecordRepository landRecordRepository;
    private final LandOwnerRepository landOwnerRepository;
    private final UserRepository userRepository;
    private final TransferRequestRepository transferRequestRepository;

    public DashboardServiceImpl(LandRecordRepository landRecordRepository,
                                LandOwnerRepository landOwnerRepository,
                                UserRepository userRepository,
                                TransferRequestRepository transferRequestRepository) {
        this.landRecordRepository = landRecordRepository;
        this.landOwnerRepository = landOwnerRepository;
        this.userRepository = userRepository;
        this.transferRequestRepository = transferRequestRepository;
    }

    @Override
    public AdminDashboardDTO getAdminDashboardStats() {
        AdminDashboardDTO dto = new AdminDashboardDTO();

        dto.setTotalLandRecords(landRecordRepository.count());
        dto.setTotalLandOwners(landOwnerRepository.count());
        dto.setTotalUsers(userRepository.count());
        dto.setPendingTransfers(transferRequestRepository.countPendingRequests());
        dto.setApprovedTransfers(transferRequestRepository.countApprovedRequests());
        dto.setRejectedTransfers(transferRequestRepository.countRejectedRequests());

        dto.setRecentRecords(landRecordRepository.findTop5ByOrderByCreatedAtDesc());
        dto.setRecentTransfers(transferRequestRepository.findTop5ByOrderByRequestDateDesc());

        // Monthly trends (past 6 calendar months)
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            String label = ym.getMonth().name().substring(0, 3) + " " + ym.getYear();
            LocalDate start = ym.atDay(1);
            LocalDate end = ym.atEndOfMonth();
            long count = landRecordRepository.countRegisteredBetween(start, end);
            dto.getMonthlyLabels().add(label);
            dto.getMonthlyData().add(count);
        }

        // District distribution
        List<Object[]> districtCounts = landRecordRepository.countRecordsByDistrict();
        for (Object[] row : districtCounts) {
            String district = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            dto.getDistrictLabels().add(district);
            dto.getDistrictData().add(count);
        }

        // Land type distribution
        List<Object[]> typeCounts = landRecordRepository.countRecordsByLandType();
        for (Object[] row : typeCounts) {
            Object typeObj = row[0];
            String typeLabel = typeObj != null ? typeObj.toString() : "UNKNOWN";
            Long count = ((Number) row[1]).longValue();
            dto.getLandTypeLabels().add(typeLabel);
            dto.getLandTypeData().add(count);
        }

        return dto;
    }

    @Override
    public OfficerDashboardDTO getOfficerDashboardStats(User officer) {
        OfficerDashboardDTO dto = new OfficerDashboardDTO();

        if (officer != null) {
            dto.setMyRegisteredRecordsCount(landRecordRepository.countByRegisteredBy(officer));
            dto.setMySubmittedTransfersCount(transferRequestRepository.countByRequestedBy(officer));
            dto.setMyRecentRecords(landRecordRepository.findTop5ByRegisteredByOrderByCreatedAtDesc(officer));
        }

        dto.setTotalSystemRecords(landRecordRepository.count());
        dto.setPendingTransfersCount(transferRequestRepository.countPendingRequests());
        dto.setRecentTransfers(transferRequestRepository.findTop5ByOrderByRequestDateDesc());

        return dto;
    }

    @Override
    public ApprovalDashboardDTO getApprovalDashboardStats() {
        ApprovalDashboardDTO dto = new ApprovalDashboardDTO();

        dto.setPendingRequestsCount(transferRequestRepository.countPendingRequests());
        dto.setApprovedRequestsCount(transferRequestRepository.countApprovedRequests());
        dto.setRejectedRequestsCount(transferRequestRepository.countRejectedRequests());
        dto.setTotalRequestsCount(transferRequestRepository.count());
        dto.setPendingRequests(transferRequestRepository.findByStatusOrderByRequestDateAsc(TransferStatus.PENDING));

        return dto;
    }
}
