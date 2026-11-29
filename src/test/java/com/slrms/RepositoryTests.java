package com.slrms;

import com.slrms.entity.*;
import com.slrms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoryTests {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private LandRecordRepository landRecordRepository;

    @Autowired
    private TransferRequestRepository transferRequestRepository;

    @Autowired
    private OwnershipHistoryRepository ownershipHistoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private Role adminRole;
    private Role officerRole;
    private User testOfficer;
    private LandOwner ownerA;
    private LandOwner ownerB;
    private LandRecord landRecord;

    @BeforeEach
    void setUp() {
        // Lookup or Create Roles
        adminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Administrator")));
        officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Land Officer")));

        // Create User
        testOfficer = User.builder()
                .username("test_officer")
                .password("$2a$12$dummyHashedPassword")
                .fullName("Test Officer")
                .email("officer@test.com")
                .phoneNumber("9999999999")
                .enabled(true)
                .accountNonLocked(true)
                .roles(Set.of(officerRole))
                .build();
        testOfficer = userRepository.save(testOfficer);

        // Create Owners
        ownerA = LandOwner.builder()
                .fullName("Ramesh Kumar")
                .guardianName("Suresh Kumar")
                .contactNumber("9876543210")
                .email("ramesh@test.com")
                .address("123 Test Street, Hyderabad")
                .idType(IdType.AADHAAR)
                .idNumberMasked("XXXXXXXX1234")
                .build();
        ownerA = landOwnerRepository.save(ownerA);

        ownerB = LandOwner.builder()
                .fullName("Sita Devi")
                .guardianName("Ram Mohan")
                .contactNumber("9876543211")
                .email("sita@test.com")
                .address("456 Park Avenue, Hyderabad")
                .idType(IdType.PAN)
                .idNumberMasked("XXXXX5678P")
                .build();
        ownerB = landOwnerRepository.save(ownerB);

        // Create Land Record
        landRecord = LandRecord.builder()
                .landId("LR-TEST-001")
                .surveyNumber("101")
                .subdivisionNumber("1A")
                .landType(LandType.AGRICULTURAL)
                .totalArea(new BigDecimal("2.5000"))
                .areaUnit(AreaUnit.ACRES)
                .propertyDescription("Test agricultural parcel")
                .registrationDate(LocalDate.now())
                .village("Test Village")
                .mandal("Test Mandal")
                .district("Test District")
                .state("Telangana")
                .postalCode("500001")
                .status(RecordStatus.ACTIVE)
                .isPublic(true)
                .currentOwner(ownerA)
                .registeredBy(testOfficer)
                .build();
        landRecord = landRecordRepository.save(landRecord);
    }

    @Test
    @DisplayName("Verify User and Role persistence and lookup")
    void testUserAndRolePersistence() {
        Optional<User> found = userRepository.findByUsername("test_officer");
        assertTrue(found.isPresent());
        assertEquals("officer@test.com", found.get().getEmail());
        assertTrue(found.get().hasRole("ROLE_LAND_OFFICER"));
        assertFalse(found.get().hasRole("ROLE_SUPER_ADMIN"));
    }

    @Test
    @DisplayName("Verify LandRecord creation and search by landId")
    void testLandRecordPersistence() {
        Optional<LandRecord> found = landRecordRepository.findByLandId("LR-TEST-001");
        assertTrue(found.isPresent());
        assertEquals("101", found.get().getSurveyNumber());
        assertEquals(ownerA.getId(), found.get().getCurrentOwner().getId());
        assertEquals(testOfficer.getId(), found.get().getRegisteredBy().getId());
    }

    @Test
    @DisplayName("Verify duplicate survey number detection")
    void testDuplicateSurveyDetection() {
        boolean exists = landRecordRepository.existsBySurveyNumberAndSubdivisionNumberAndVillageAndMandalAndDistrict(
                "101", "1A", "Test Village", "Test Mandal", "Test District");
        assertTrue(exists, "Should detect existing survey number in the same village/mandal/district");

        boolean notExists = landRecordRepository.existsBySurveyNumberAndSubdivisionNumberAndVillageAndMandalAndDistrict(
                "999", "1A", "Test Village", "Test Mandal", "Test District");
        assertFalse(notExists, "Non-existent survey number should return false");
    }

    @Test
    @DisplayName("Verify TransferRequest creation and conflicting pending transfer check")
    void testTransferRequestWorkflow() {
        TransferRequest request = TransferRequest.builder()
                .requestNumber("TR-TEST-001")
                .landRecord(landRecord)
                .currentOwner(ownerA)
                .newOwner(ownerB)
                .requestedBy(testOfficer)
                .status(TransferStatus.PENDING)
                .transferReason("Sale deed execution")
                .build();
        transferRequestRepository.save(request);

        // Test rule: Prevent multiple conflicting pending transfers for the same land record
        boolean hasPending = transferRequestRepository.existsByLandRecordIdAndStatusIn(
                landRecord.getId(), List.of(TransferStatus.PENDING, TransferStatus.UNDER_REVIEW));
        assertTrue(hasPending, "Should detect active pending transfer for this land record");

        assertEquals(1, transferRequestRepository.countPendingRequests());
    }

    @Test
    @DisplayName("Verify OwnershipHistory preservation")
    void testOwnershipHistoryPreservation() {
        OwnershipHistory history = OwnershipHistory.builder()
                .landRecord(landRecord)
                .previousOwner(ownerA)
                .newOwner(ownerB)
                .transferDate(LocalDateTime.now())
                .approvedBy(testOfficer)
                .remarks("Title deed approved")
                .blockchainHash("a1b2c3d4e5f678901234567890abcdef1234567890abcdef1234567890abcdef")
                .build();
        ownershipHistoryRepository.save(history);

        List<OwnershipHistory> histories = ownershipHistoryRepository.findByLandRecordIdOrderByTransferDateDesc(landRecord.getId());
        assertEquals(1, histories.size());
        assertEquals(ownerA.getId(), histories.get(0).getPreviousOwner().getId());
        assertEquals(ownerB.getId(), histories.get(0).getNewOwner().getId());
        assertNotNull(histories.get(0).getBlockchainHash());
    }

    @Test
    @DisplayName("Verify AuditLog event creation and query")
    void testAuditLogCreation() {
        AuditLog log = AuditLog.builder()
                .user(testOfficer)
                .username("test_officer")
                .userRole("ROLE_LAND_OFFICER")
                .action("LAND_REGISTRATION")
                .entityType("LAND_RECORD")
                .entityId(landRecord.getLandId())
                .ipAddress("127.0.0.1")
                .description("Registered new land parcel")
                .build();
        auditLogRepository.save(log);

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertFalse(logs.isEmpty());
        assertEquals("LAND_REGISTRATION", logs.get(0).getAction());
        assertEquals("LAND_RECORD", logs.get(0).getEntityType());
    }
}
