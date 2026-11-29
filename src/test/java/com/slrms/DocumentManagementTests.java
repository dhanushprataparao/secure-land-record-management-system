package com.slrms;

import com.slrms.entity.*;
import com.slrms.repository.*;
import com.slrms.service.FileStorageService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DocumentManagementTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private LandDocumentRepository landDocumentRepository;

    @Autowired
    private LandRecordRepository landRecordRepository;

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private User officerUser;
    private User adminUser;
    private LandRecord testRecord;
    private LandDocument testDocument;

    @BeforeEach
    void setUp() throws Exception {
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));
        Role adminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Admin")));

        officerUser = userRepository.findByUsername("test_officer_doc")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_officer_doc")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Test Officer Doc")
                            .email("officer_doc@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(officerRole))
                            .build();
                    return userRepository.save(u);
                });

        adminUser = userRepository.findByUsername("test_admin_doc")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_admin_doc")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Test Admin Doc")
                            .email("admin_doc@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(adminRole))
                            .build();
                    return userRepository.save(u);
                });

        LandOwner owner = LandOwner.builder()
                .fullName("Document Owner")
                .guardianName("Guardian")
                .contactNumber("9876543210")
                .address("Document Test Address")
                .idType(IdType.AADHAAR)
                .idNumberMasked("XXXXXXXX8888")
                .build();
        owner = landOwnerRepository.save(owner);

        testRecord = LandRecord.builder()
                .landId("LR-TEST-DOC-01")
                .surveyNumber("404")
                .subdivisionNumber("1")
                .landType(LandType.AGRICULTURAL)
                .totalArea(new BigDecimal("3.0000"))
                .areaUnit(AreaUnit.ACRES)
                .propertyDescription("Test parcel for document management")
                .registrationDate(LocalDate.now())
                .village("Test Village")
                .mandal("Test Mandal")
                .district("Test District")
                .state("Telangana")
                .postalCode("500001")
                .status(RecordStatus.ACTIVE)
                .isPublic(true)
                .currentOwner(owner)
                .registeredBy(officerUser)
                .build();
        testRecord = landRecordRepository.save(testRecord);

        // Store a real file in test storage
        MockMultipartFile file = new MockMultipartFile(
                "file", "sample_title_deed.pdf", "application/pdf", "Mock PDF file content for testing".getBytes());
        FileStorageService.StoredFile stored = fileStorageService.store(file);

        testDocument = LandDocument.builder()
                .documentName("Sample Title Deed")
                .fileName(stored.storedFilename())
                .filePath(stored.storedFilename())
                .contentType("application/pdf")
                .fileSize(stored.size())
                .documentType(DocumentType.SALE_DEED)
                .sha256Hash(stored.sha256Hash())
                .landRecord(testRecord)
                .uploadedBy(officerUser)
                .build();
        testDocument = landDocumentRepository.save(testDocument);
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER can list documents in registry")
    void testListDocuments() throws Exception {
        mockMvc.perform(get("/documents"))
                .andExpect(status().isOk())
                .andExpect(view().name("documents/list"))
                .andExpect(model().attributeExists("documents"))
                .andExpect(model().attributeExists("documentTypes"));
    }

    @Test
    @WithMockUser(username = "citizen", roles = {"PUBLIC_USER"})
    @DisplayName("PUBLIC_USER cannot access internal document registry (HTTP 403)")
    void testPublicUserCannotAccessDocuments() throws Exception {
        mockMvc.perform(get("/documents"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "test_officer_doc", roles = {"LAND_OFFICER"})
    @DisplayName("Authorized officer can download document with Content-Disposition header")
    void testDownloadDocument() throws Exception {
        mockMvc.perform(get("/documents/download/" + testDocument.getId()))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Disposition"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("Sample Title Deed")))
                .andExpect(content().contentType("application/pdf"));

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "DOCUMENT_DOWNLOADED".equals(l.getAction())));
    }

    @Test
    @DisplayName("File storage rejects invalid file types (e.g. .exe or script files)")
    void testInvalidFileTypeRejection() {
        MockMultipartFile exeFile = new MockMultipartFile(
                "file", "malicious.exe", "application/x-msdownload", "MALICIOUS".getBytes());
        assertThrows(IllegalArgumentException.class, () -> fileStorageService.store(exeFile));

        MockMultipartFile shFile = new MockMultipartFile(
                "file", "script.sh", "text/x-shellscript", "echo hello".getBytes());
        assertThrows(IllegalArgumentException.class, () -> fileStorageService.store(shFile));
    }

    @Test
    @DisplayName("File storage computes SHA-256 hash for uploaded file")
    void testSha256HashComputation() throws Exception {
        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "valid.pdf", "application/pdf", "Valid legal document content".getBytes());
        FileStorageService.StoredFile stored = fileStorageService.store(validPdf);

        assertNotNull(stored.sha256Hash());
        assertEquals(64, stored.sha256Hash().length(), "SHA-256 hash must be 64 hexadecimal characters");
    }

    @Test
    @WithMockUser(username = "test_admin_doc", roles = {"SUPER_ADMIN"})
    @DisplayName("SUPER_ADMIN can delete document through controlled process with justification")
    void testSuperAdminCanDeleteDocument() throws Exception {
        mockMvc.perform(post("/documents/delete/" + testDocument.getId())
                        .param("reason", "Administrative rectification: duplicate deed replaced")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/documents"));

        assertFalse(landDocumentRepository.existsById(testDocument.getId()), "Document should be deleted from DB");

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "DOCUMENT_DELETED".equals(l.getAction())));
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER cannot delete documents (HTTP 403 Forbidden)")
    void testOfficerCannotDeleteDocument() throws Exception {
        mockMvc.perform(post("/documents/delete/" + testDocument.getId())
                        .param("reason", "Officer attempt")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
