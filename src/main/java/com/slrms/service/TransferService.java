package com.slrms.service;

import com.slrms.dto.TransferRequestDTO;
import com.slrms.entity.OwnershipHistory;
import com.slrms.entity.TransferRequest;
import com.slrms.entity.TransferStatus;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface TransferService {

    TransferRequest createTransferRequest(TransferRequestDTO dto, User requestingOfficer) throws IOException;

    TransferRequest approveTransfer(Long requestId, String remarks, User approvingOfficer);

    TransferRequest rejectTransfer(Long requestId, String remarks, User approvingOfficer);

    Optional<TransferRequest> findById(Long id);

    Optional<TransferRequest> findByRequestNumber(String requestNumber);

    Page<TransferRequest> searchTransfers(TransferStatus status, String keyword, Pageable pageable);

    List<OwnershipHistory> getOwnershipHistory(Long landRecordId);

    boolean hasActivePendingTransfer(Long landRecordId);

    long countPendingRequests();

    long countApprovedRequests();

    long countRejectedRequests();
}
