package com.slrms.service.impl;

import com.slrms.dto.LandRegistrationDTO;
import com.slrms.entity.*;
import com.slrms.repository.LandDocumentRepository;
import com.slrms.repository.LandOwnerRepository;
import com.slrms.repository.LandRecordRepository;
import com.slrms.repository.OwnershipHistoryRepository;
import com.slrms.service.AuditService;
import com.slrms.service.FileStorageService;
import com.slrms.service.LandService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class LandServiceImpl implements LandService {

    private final LandRecordRepository landRecordRepository;
    private final LandOwnerRepository landOwnerRepository;
    private final LandDocumentRepository landDocumentRepository;
    private final OwnershipHistoryRepository ownershipHistoryRepository;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    public LandServiceImpl(LandRecordRepository landRecordRepository,
                           LandOwnerRepository landOwnerRepository,
                           LandDocumentRepository landDocumentRepository,
                           OwnershipHistoryRepository ownershipHistoryRepository,
                           FileStorageService fileStorageService,
                           AuditService auditService) {
        this.landRecordRepository = landRecordRepository;
        this.landOwnerRepository = landOwnerRepository;
        this.landDocumentRepository = landDocumentRepository;
        this.ownershipHistoryRepository = ownershipHistoryRepository;
        this.fileStorageService = fileStorageService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public LandRecord registerLand(LandRegistrationDTO dto, User registeringOfficer) throws IOException {
        // 1. Validate survey number uniqueness
        if (isSurveyNumberDuplicate(dto.getSurveyNumber(), dto.getSubdivisionNumber(),
                dto.getVillage(), dto.getMandal(), dto.getDistrict())) {
            throw new IllegalArgumentException(String.format(
                    "Land parcel with Survey No. %s/%s already exists in %s village, %s mandal, %s district.",
                    dto.getSurveyNumber(), dto.getSubdivisionNumber(), dto.getVillage(), dto.getMandal(), dto.getDistrict()));
        }

        // 2. Generate unique Land ID
        String landId = generateUniqueLandId();

        // 3. Create & persist Land Owner (with masked identification number)
        String maskedIdNumber = maskIdNumber(dto.getIdNumber());
        LandOwner owner = LandOwner.builder()
                .fullName(dto.getOwnerFullName().trim())
                .guardianName(dto.getGuardianName().trim())
                .contactNumber(dto.getContactNumber().trim())
                .email(dto.getEmail() != null ? dto.getEmail().trim() : null)
                .address(dto.getAddress().trim())
                .idType(dto.getIdType())
                .idNumberMasked(maskedIdNumber)
                .build();
        owner = landOwnerRepository.save(owner);

        // 4. Create & persist Land Record
        LandRecord record = LandRecord.builder()
                .landId(landId)
                .surveyNumber(dto.getSurveyNumber().trim())
                .subdivisionNumber(dto.getSubdivisionNumber().trim())
                .landType(dto.getLandType())
                .totalArea(dto.getTotalArea())
                .areaUnit(dto.getAreaUnit())
                .propertyDescription(dto.getPropertyDescription() != null ? dto.getPropertyDescription().trim() : "")
                .registrationDate(dto.getRegistrationDate() != null ? dto.getRegistrationDate() : LocalDate.now())
                .village(dto.getVillage().trim())
                .mandal(dto.getMandal().trim())
                .district(dto.getDistrict().trim())
                .state(dto.getState().trim())
                .postalCode(dto.getPostalCode().trim())
                .status(RecordStatus.ACTIVE)
                .isPublic(dto.isPublic())
                .currentOwner(owner)
                .registeredBy(registeringOfficer)
                .build();
        record = landRecordRepository.save(record);

        // 5. Create initial Ownership History entry
        OwnershipHistory history = OwnershipHistory.builder()
                .landRecord(record)
                .previousOwner(owner)
                .newOwner(owner)
                .transferDate(LocalDateTime.now())
                .approvedBy(registeringOfficer)
                .remarks("Initial land title registration and cadastral verification")
                .build();
        ownershipHistoryRepository.save(history);

        // 6. Process uploaded documents securely
        saveDocumentIfPresent(dto.getDeedFile(), DocumentType.SALE_DEED, "Title Deed", record, registeringOfficer);
        saveDocumentIfPresent(dto.getOwnershipProofFile(), DocumentType.OWNERSHIP_PROOF, "Proof of Ownership", record, registeringOfficer);
        saveDocumentIfPresent(dto.getIdentityProofFile(), DocumentType.IDENTITY_PROOF, "Owner Identity Proof", record, registeringOfficer);

        // 7. Audit log the registration
        auditService.log(registeringOfficer, "LAND_REGISTRATION", "LAND_RECORD", record.getLandId(),
                String.format("Registered land record %s (Survey %s/%s) in %s, %s by officer %s",
                        record.getLandId(), record.getSurveyNumber(), record.getSubdivisionNumber(),
                        record.getVillage(), record.getDistrict(), registeringOfficer.getUsername()));

        return record;
    }

    private void saveDocumentIfPresent(MultipartFile file, DocumentType type, String docName,
                                       LandRecord record, User officer) throws IOException {
        if (file != null && !file.isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.store(file);
            LandDocument document = LandDocument.builder()
                    .documentName(docName + " - " + stored.originalFilename())
                    .fileName(stored.storedFilename())
                    .filePath(stored.storedFilename())
                    .contentType(stored.contentType())
                    .fileSize(stored.size())
                    .documentType(type)
                    .sha256Hash(stored.sha256Hash())
                    .landRecord(record)
                    .uploadedBy(officer)
                    .build();
            landDocumentRepository.save(document);
        }
    }

    @Override
    public boolean isSurveyNumberDuplicate(String surveyNumber, String subdivisionNumber,
                                          String village, String mandal, String district) {
        return landRecordRepository.existsBySurveyNumberAndSubdivisionNumberAndVillageAndMandalAndDistrict(
                surveyNumber.trim(), subdivisionNumber.trim(), village.trim(), mandal.trim(), district.trim());
    }

    @Override
    public synchronized String generateUniqueLandId() {
        int year = Year.now().getValue();
        Random random = new Random();
        String landId;
        int attempts = 0;
        do {
            int seq = 10000 + random.nextInt(90000);
            landId = String.format("LR-%d-%05d", year, seq);
            attempts++;
            if (attempts > 100) {
                landId = "LR-" + year + "-" + System.currentTimeMillis() % 100000;
                break;
            }
        } while (landRecordRepository.existsByLandId(landId));
        return landId;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LandRecord> findByLandId(String landId) {
        return landRecordRepository.findByLandId(landId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LandRecord> findById(Long id) {
        return landRecordRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LandRecord> searchRecords(String keyword, String district, String village,
                                         LandType landType, RecordStatus status, Pageable pageable) {
        return landRecordRepository.searchAndFilter(keyword, district, village, landType, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LandRecord> publicSearch(String keyword, String district, Pageable pageable) {
        return landRecordRepository.publicSearch(keyword, district, pageable);
    }

    @Override
    @Transactional
    public LandRecord updatePermittedInfo(Long id, String description, boolean isPublic, User officer) {
        LandRecord record = landRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found with id: " + id));

        String prevValue = "description=" + record.getPropertyDescription() + ", isPublic=" + record.isPublic();
        record.setPropertyDescription(description != null ? description.trim() : "");
        record.setPublic(isPublic);
        String newValue = "description=" + record.getPropertyDescription() + ", isPublic=" + record.isPublic();

        LandRecord saved = landRecordRepository.save(record);

        auditService.log(officer, "LAND_RECORD_UPDATED", "LAND_RECORD", record.getLandId(),
                "Updated permitted metadata for land record " + record.getLandId(),
                prevValue, newValue, null);

        return saved;
    }

    @Override
    @Transactional
    public void deactivateLand(Long id, String reason, User officer) {
        LandRecord record = landRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Land record not found with id: " + id));

        RecordStatus prevStatus = record.getStatus();
        record.setStatus(RecordStatus.INACTIVE);
        landRecordRepository.save(record);

        auditService.log(officer, "LAND_RECORD_DEACTIVATED", "LAND_RECORD", record.getLandId(),
                "Deactivated land record " + record.getLandId() + ". Reason: " + reason,
                prevStatus.name(), RecordStatus.INACTIVE.name(), null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctDistricts() {
        return landRecordRepository.findDistinctDistricts();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctVillages(String district) {
        return landRecordRepository.findDistinctVillagesByDistrict(district);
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
