package com.slrms;

import com.slrms.dto.TransferRequestDTO;
import com.slrms.entity.*;
import com.slrms.repository.*;
import com.slrms.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OwnershipTransferTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransferService transferService;

    @Autowired
    private LandRecordRepository landRecordRepository;

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private OwnershipHistoryRepository ownershipHistoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private User submittingOfficer;
    private User approvingOfficer;
    private LandOwner initialOwner;
    private LandRecord testLandRecord;

    @BeforeEach
    void setUp() {
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));
        Role approverRole = roleRepository.findByName("ROLE_APPROVING_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_APPROVING_OFFICER", "Approver")));

        submittingOfficer = userRepository.findByUsername("test_submitting_officer")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_submitting_officer")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Submitting Officer")
                            .email("submit_off@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(officerRole))
                            .build();
                    return userRepository.save(u);
                });

        approvingOfficer = userRepository.findByUsername("test_approving_officer")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_approving_officer")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Approving Officer")
                            .email("approve_off@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(approverRole))
                            .build();
                    return userRepository.save(u);
                });

        initialOwner = LandOwner.builder()
                .fullName("Original Owner A")
                .guardianName("Guardian A")
                .contactNumber("9876543210")
                .email("ownerA@test.com")
                .address("Old Address, Hyderabad")
                .idType(IdType.AADHAAR)
                .idNumberMasked("XXXXXXXX1111")
                .build();
        initialOwner = landOwnerRepository.save(initialOwner);

        testLandRecord = LandRecord.builder()
                .landId("LR-TEST-TRANS-01")
                .surveyNumber("303")
                .subdivisionNumber("4D")
                .landType(LandType.COMMERCIAL)
                .totalArea(new BigDecimal("1.5000"))
                .areaUnit(AreaUnit.ACRES)
                .propertyDescription("Commercial property near highway")
                .registrationDate(LocalDate.now())
                .village("Kompally")
                .mandal("Quthbullapur")
                .district("Medchal")
                .state("Telangana")
                .postalCode("500100")
                .status(RecordStatus.ACTIVE)
                .isPublic(true)
                .currentOwner(initialOwner)
                .registeredBy(submittingOfficer)
                .build();
        testLandRecord = landRecordRepository.save(testLandRecord);
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER can view transfers list and create form")
    void testViewTransfersListAndCreateForm() throws Exception {
        mockMvc.perform(get("/transfers"))
                .andExpect(status().isOk())
                .andExpect(view().name("transfer/list"))
                .andExpect(model().attributeExists("transfers"));

        mockMvc.perform(get("/transfers/create").param("landId", testLandRecord.getLandId()))
                .andExpect(status().isOk())
                .andExpect(view().name("transfer/create"))
                .andExpect(model().attributeExists("transferDTO"))
                .andExpect(model().attributeExists("targetLand"));
    }

    @Test
    @DisplayName("Service creates transfer request with PENDING status and audit log")
    void testCreateTransferRequest() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setLandId(testLandRecord.getLandId());
        dto.setNewOwnerFullName("Buyer Owner B");
        dto.setNewGuardianName("Father B");
        dto.setNewContactNumber("9123456789");
        dto.setNewEmail("buyerB@test.com");
        dto.setNewAddress("New Residence, Hyderabad");
        dto.setNewIdType(IdType.PAN);
        dto.setNewIdNumber("ABCDE9999K");
        dto.setTransferReason("Registered Sale Deed No. 4567/2026");

        MockMultipartFile deed = new MockMultipartFile(
                "transferDeedFile", "sale_deed.pdf", "application/pdf", "Sale Deed Content".getBytes());
        dto.setTransferDeedFile(deed);

        TransferRequest request = transferService.createTransferRequest(dto, submittingOfficer);

        assertNotNull(request.getId());
        assertTrue(request.getRequestNumber().startsWith("TR-"));
        assertEquals(TransferStatus.PENDING, request.getStatus());
        assertEquals("Buyer Owner B", request.getNewOwner().getFullName());
        assertEquals("XXXXXX999K", request.getNewOwner().getIdNumberMasked(), "New owner ID must be masked");
        assertEquals(initialOwner.getId(), request.getCurrentOwner().getId());

        assertTrue(transferService.hasActivePendingTransfer(testLandRecord.getId()));

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "TRANSFER_REQUEST_CREATED".equals(l.getAction())));
    }

    @Test
    @DisplayName("Prevent conflicting multiple pending transfers for same land record")
    void testPreventConflictingPendingTransfers() throws Exception {
        TransferRequestDTO dto1 = new TransferRequestDTO();
        dto1.setLandId(testLandRecord.getLandId());
        dto1.setNewOwnerFullName("Buyer 1");
        dto1.setNewGuardianName("Guardian 1");
        dto1.setNewContactNumber("9123456781");
        dto1.setNewAddress("Address 1");
        dto1.setNewIdType(IdType.AADHAAR);
        dto1.setNewIdNumber("111122223333");
        dto1.setTransferReason("Sale deed 1");

        transferService.createTransferRequest(dto1, submittingOfficer);

        // Attempt second transfer while first is still pending
        TransferRequestDTO dto2 = new TransferRequestDTO();
        dto2.setLandId(testLandRecord.getLandId());
        dto2.setNewOwnerFullName("Buyer 2");
        dto2.setNewGuardianName("Guardian 2");
        dto2.setNewContactNumber("9123456782");
        dto2.setNewAddress("Address 2");
        dto2.setNewIdType(IdType.AADHAAR);
        dto2.setNewIdNumber("444455556666");
        dto2.setTransferReason("Sale deed 2");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> transferService.createTransferRequest(dto2, submittingOfficer));
        assertTrue(ex.getMessage().contains("already pending"), "Must reject concurrent pending transfer requests");
    }

    @Test
    @DisplayName("Self-approval prevention: Officer cannot approve their own submitted request")
    void testSelfApprovalPrevention() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setLandId(testLandRecord.getLandId());
        dto.setNewOwnerFullName("Buyer C");
        dto.setNewGuardianName("Guardian C");
        dto.setNewContactNumber("9123456783");
        dto.setNewAddress("Address C");
        dto.setNewIdType(IdType.PAN);
        dto.setNewIdNumber("XYZAB1234C");
        dto.setTransferReason("Sale agreement");

        TransferRequest request = transferService.createTransferRequest(dto, submittingOfficer);

        // Submitting officer attempts to approve their own request
        SecurityException ex = assertThrows(SecurityException.class,
                () -> transferService.approveTransfer(request.getId(), "Self-approving", submittingOfficer));
        assertTrue(ex.getMessage().contains("strictly prohibited"), "Must enforce self-approval prevention rule");
    }

    @Test
    @DisplayName("Approved transfer updates title ownership transactionally and preserves history")
    void testSuccessfulTransferApprovalWorkflow() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setLandId(testLandRecord.getLandId());
        dto.setNewOwnerFullName("Legal Buyer D");
        dto.setNewGuardianName("Guardian D");
        dto.setNewContactNumber("9123456784");
        dto.setNewAddress("Address D");
        dto.setNewIdType(IdType.AADHAAR);
        dto.setNewIdNumber("999988887777");
        dto.setTransferReason("Registered deed executed");

        TransferRequest request = transferService.createTransferRequest(dto, submittingOfficer);

        // Approving officer approves the transfer
        TransferRequest approved = transferService.approveTransfer(request.getId(), "Verified with SRO registry", approvingOfficer);

        assertEquals(TransferStatus.APPROVED, approved.getStatus());
        assertEquals(approvingOfficer.getId(), approved.getReviewedBy().getId());

        // Check LandRecord ownership updated
        LandRecord updatedLand = landRecordRepository.findByLandId(testLandRecord.getLandId()).orElseThrow();
        assertEquals("Legal Buyer D", updatedLand.getCurrentOwner().getFullName(), "Ownership must be updated to new owner");

        // Check OwnershipHistory is preserved
        List<OwnershipHistory> history = ownershipHistoryRepository.findByLandRecordIdOrderByTransferDateDesc(testLandRecord.getId());
        assertFalse(history.isEmpty());
        assertEquals("Legal Buyer D", history.get(0).getNewOwner().getFullName());
        assertEquals(initialOwner.getId(), history.get(0).getPreviousOwner().getId());
        assertNotNull(history.get(0).getBlockchainHash(), "Integrity hash must be generated");

        // Verify audit log
        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "TRANSFER_APPROVED".equals(l.getAction())));
    }

    @Test
    @DisplayName("Rejected transfer does NOT change land ownership")
    void testTransferRejectionPreservesOriginalOwnership() throws Exception {
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setLandId(testLandRecord.getLandId());
        dto.setNewOwnerFullName("Rejected Buyer E");
        dto.setNewGuardianName("Guardian E");
        dto.setNewContactNumber("9123456785");
        dto.setNewAddress("Address E");
        dto.setNewIdType(IdType.PAN);
        dto.setNewIdNumber("ABCDE5555M");
        dto.setTransferReason("Disputed contract");

        TransferRequest request = transferService.createTransferRequest(dto, submittingOfficer);

        // Approving officer rejects
        TransferRequest rejected = transferService.rejectTransfer(
                request.getId(), "Incomplete stamp duty and forged signature suspect", approvingOfficer);

        assertEquals(TransferStatus.REJECTED, rejected.getStatus());

        // Land ownership MUST remain with original owner!
        LandRecord unchangedLand = landRecordRepository.findByLandId(testLandRecord.getLandId()).orElseThrow();
        assertEquals(initialOwner.getId(), unchangedLand.getCurrentOwner().getId(),
                "Rejected transfer must NEVER alter original ownership");

        // Verify audit log
        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "TRANSFER_REJECTED".equals(l.getAction())));
    }
}
