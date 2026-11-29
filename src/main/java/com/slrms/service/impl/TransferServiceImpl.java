package com.slrms.service.impl;

import com.slrms.dto.TransferRequestDTO;
import com.slrms.entity.*;
import com.slrms.repository.*;
import com.slrms.service.AuditService;
import com.slrms.service.FileStorageService;
import com.slrms.service.TransferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class TransferServiceImpl implements TransferService {

    private final TransferRequestRepository transferRequestRepository;
    private final LandRecordRepository landRecordRepository;
    private final LandOwnerRepository landOwnerRepository;
    private final LandDocumentRepository landDocumentRepository;
    private final OwnershipHistoryRepository ownershipHistoryRepository;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    public TransferServiceImpl(TransferRequestRepository transferRequestRepository,
                               LandRecordRepository landRecordRepository,
                               LandOwnerRepository landOwnerRepository,
                               LandDocumentRepository landDocumentRepository,
                               OwnershipHistoryRepository ownershipHistoryRepository,
                               FileStorageService fileStorageService,
                               AuditService auditService) {
        this.transferRequestRepository = transferRequestRepository;
        this.landRecordRepository = landRecordRepository;
        this.landOwnerRepository = landOwnerRepository;
        this.landDocumentRepository = landDocumentRepository;
        this.ownershipHistoryRepository = ownershipHistoryRepository;
        this.fileStorageService = fileStorageService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public TransferRequest createTransferRequest(TransferRequestDTO dto, User requestingOfficer) throws IOException {
        // 1. Retrieve land record
        LandRecord record = landRecordRepository.findByLandId(dto.getLandId())
                .orElseThrow(() -> new IllegalArgumentException("Land record not found: " + dto.getLandId()));

        if (record.getStatus() != RecordStatus.ACTIVE) {
            throw new IllegalStateException("Ownership transfers can only be requested for ACTIVE land records. Current status: " + record.getStatus());
        }

        // 2. Prevent multiple conflicting pending transfers for the same land record
        if (hasActivePendingTransfer(record.getId())) {
            throw new IllegalStateException("A transfer request is already pending or under review for Land ID: " + record.getLandId() + ". Multiple concurrent transfers are prohibited.");
        }

        // 3. Create proposed new owner entity (masked ID)
        String maskedId = maskIdNumber(dto.getNewIdNumber());
        LandOwner newOwner = LandOwner.builder()
                .fullName(dto.getNewOwnerFullName().trim())
                .guardianName(dto.getNewGuardianName().trim())
                .contactNumber(dto.getNewContactNumber().trim())
                .email(dto.getNewEmail() != null ? dto.getNewEmail().trim() : null)
                .address(dto.getNewAddress().trim())
                .idType(dto.getNewIdType())
                .idNumberMasked(maskedId)
                .build();
        newOwner = landOwnerRepository.save(newOwner);

        // 4. Generate unique request number
        String requestNumber = generateUniqueRequestNumber();

        // 5. Build and persist transfer request
        TransferRequest request = TransferRequest.builder()
                .requestNumber(requestNumber)
                .landRecord(record)
                .currentOwner(record.getCurrentOwner())
                .newOwner(newOwner)
                .requestedBy(requestingOfficer)
                .status(TransferStatus.PENDING)
                .transferReason(dto.getTransferReason().trim())
                .build();
        request = transferRequestRepository.save(request);

        // 6. Upload supporting deed document if provided
        if (dto.getTransferDeedFile() != null && !dto.getTransferDeedFile().isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.store(dto.getTransferDeedFile());
            LandDocument document = LandDocument.builder()
                    .documentName("Transfer Deed (" + requestNumber + ") - " + stored.originalFilename())
                    .fileName(stored.storedFilename())
                    .filePath(stored.storedFilename())
                    .contentType(stored.contentType())
                    .fileSize(stored.size())
                    .documentType(DocumentType.MUTATION_ORDER)
                    .sha256Hash(stored.sha256Hash())
                    .landRecord(record)
                    .transferRequest(request)
                    .uploadedBy(requestingOfficer)
                    .build();
            landDocumentRepository.save(document);
        }

        // 7. Audit log the creation
        auditService.log(requestingOfficer, "TRANSFER_REQUEST_CREATED", "TRANSFER_REQUEST", request.getRequestNumber(),
                String.format("Transfer request %s submitted for Land %s from '%s' to '%s' by %s",
                        request.getRequestNumber(), record.getLandId(), record.getCurrentOwner().getFullName(),
                        newOwner.getFullName(), requestingOfficer.getUsername()));

        return request;
    }

    @Override
    @Transactional
    public TransferRequest approveTransfer(Long requestId, String remarks, User approvingOfficer) {
        TransferRequest request = transferRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Transfer request not found with id: " + requestId));

        if (request.getStatus() != TransferStatus.PENDING && request.getStatus() != TransferStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only PENDING or UNDER_REVIEW transfers can be approved. Current status: " + request.getStatus());
        }

        // Rule: An officer must not approve their own request
        if (request.getRequestedBy().getId().equals(approvingOfficer.getId())) {
            throw new SecurityException("Conflict of Interest Violation: An officer is strictly prohibited from approving their own submitted transfer request.");
        }

        LandRecord landRecord = request.getLandRecord();
        LandOwner previousOwner = request.getCurrentOwner();
        LandOwner newOwner = request.getNewOwner();

        // Transactional step 1: Update current ownership of land record
        landRecord.setCurrentOwner(newOwner);
        landRecordRepository.save(landRecord);

        // Transactional step 2: Record in ownership history (Preserves past ownership!)
        String blockchainIntegrityHash = computeIntegrityHash(landRecord.getLandId(), previousOwner.getId(), newOwner.getId(), approvingOfficer.getUsername());
        OwnershipHistory history = OwnershipHistory.builder()
                .landRecord(landRecord)
                .previousOwner(previousOwner)
                .newOwner(newOwner)
                .transferRequest(request)
                .transferDate(LocalDateTime.now())
                .approvedBy(approvingOfficer)
                .remarks(remarks != null && !remarks.isBlank() ? remarks.trim() : "Transfer approved following document verification.")
                .blockchainHash(blockchainIntegrityHash)
                .build();
        ownershipHistoryRepository.save(history);

        // Transactional step 3: Update transfer request status
        request.setStatus(TransferStatus.APPROVED);
        request.setReviewedBy(approvingOfficer);
        request.setReviewDate(LocalDateTime.now());
        request.setReviewRemarks(remarks != null ? remarks.trim() : "Approved");
        TransferRequest updatedRequest = transferRequestRepository.save(request);

        // Audit log
        auditService.log(approvingOfficer, "TRANSFER_APPROVED", "TRANSFER_REQUEST", request.getRequestNumber(),
                String.format("Ownership transfer %s APPROVED for Land %s. New owner: %s. Approved by: %s",
                        request.getRequestNumber(), landRecord.getLandId(), newOwner.getFullName(), approvingOfficer.getUsername()),
                previousOwner.getFullName(), newOwner.getFullName(), null);

        return updatedRequest;
    }

    @Override
    @Transactional
    public TransferRequest rejectTransfer(Long requestId, String remarks, User approvingOfficer) {
        TransferRequest request = transferRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Transfer request not found with id: " + requestId));

        if (request.getStatus() != TransferStatus.PENDING && request.getStatus() != TransferStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only PENDING or UNDER_REVIEW transfers can be rejected. Current status: " + request.getStatus());
        }

        // Rule: Self-review check
        if (request.getRequestedBy().getId().equals(approvingOfficer.getId())) {
            throw new SecurityException("Conflict of Interest: An officer cannot review or reject their own request.");
        }

        if (remarks == null || remarks.trim().length() < 5) {
            throw new IllegalArgumentException("A valid rejection justification reason (minimum 5 characters) is mandatory.");
        }

        // Update status only - land record ownership remains unchanged!
        request.setStatus(TransferStatus.REJECTED);
        request.setReviewedBy(approvingOfficer);
        request.setReviewDate(LocalDateTime.now());
        request.setReviewRemarks(remarks.trim());
        TransferRequest updatedRequest = transferRequestRepository.save(request);

        auditService.log(approvingOfficer, "TRANSFER_REJECTED", "TRANSFER_REQUEST", request.getRequestNumber(),
                String.format("Ownership transfer %s REJECTED for Land %s. Reason: %s",
                        request.getRequestNumber(), request.getLandRecord().getLandId(), remarks.trim()),
                null, null, null);

        return updatedRequest;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransferRequest> findById(Long id) {
        return transferRequestRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransferRequest> findByRequestNumber(String requestNumber) {
        return transferRequestRepository.findByRequestNumber(requestNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransferRequest> searchTransfers(TransferStatus status, String keyword, Pageable pageable) {
        return transferRequestRepository.searchAndFilter(status, keyword, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnershipHistory> getOwnershipHistory(Long landRecordId) {
        return ownershipHistoryRepository.findByLandRecordIdOrderByTransferDateDesc(landRecordId);
    }

    @Override
    public boolean hasActivePendingTransfer(Long landRecordId) {
        return transferRequestRepository.existsByLandRecordIdAndStatusIn(
                landRecordId, List.of(TransferStatus.PENDING, TransferStatus.UNDER_REVIEW));
    }

    @Override
    public long countPendingRequests() {
        return transferRequestRepository.countPendingRequests();
    }

    @Override
    public long countApprovedRequests() {
        return transferRequestRepository.countApprovedRequests();
    }

    @Override
    public long countRejectedRequests() {
        return transferRequestRepository.countRejectedRequests();
    }

    private synchronized String generateUniqueRequestNumber() {
        int year = Year.now().getValue();
        Random random = new Random();
        String reqNo;
        int attempts = 0;
        do {
            int seq = 10000 + random.nextInt(90000);
            reqNo = String.format("TR-%d-%05d", year, seq);
            attempts++;
            if (attempts > 100) {
                reqNo = "TR-" + year + "-" + System.currentTimeMillis() % 100000;
                break;
            }
        } while (transferRequestRepository.existsByRequestNumber(reqNo));
        return reqNo;
    }

    private String computeIntegrityHash(String landId, Long prevOwnerId, Long newOwnerId, String approver) {
        try {
            String payload = landId + ":" + prevOwnerId + "->" + newOwnerId + ":" + approver + ":" + System.currentTimeMillis();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    private String maskIdNumber(String idNumber) {
        if (idNumber == null || idNumber.isBlank()) return "XXXX";
        String clean = idNumber.replaceAll("\\s+", "");
        if (clean.length() <= 4) return "XXXX" + clean;
        int unmaskedLen = 4;
        int maskedLen = clean.length() - unmaskedLen;
        return "X".repeat(maskedLen) + clean.substring(clean.length() - unmaskedLen);
    }
}
