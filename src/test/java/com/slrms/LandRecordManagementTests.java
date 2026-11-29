package com.slrms;

import com.slrms.entity.*;
import com.slrms.repository.AuditLogRepository;
import com.slrms.repository.LandOwnerRepository;
import com.slrms.repository.LandRecordRepository;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class LandRecordManagementTests {

    @Autowired
    private MockMvc mockMvc;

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

    private LandRecord testRecord;

    @BeforeEach
    void setUp() {
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));
        Role adminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Admin")));

        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password("$2a$12$dummyPasswordHash")
                    .fullName("System Admin")
                    .email("admin_mgmt@test.com")
                    .enabled(true)
                    .accountNonLocked(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
        }

        User officer = userRepository.findByUsername("test_officer_mgmt")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_officer_mgmt")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Test Officer Mgmt")
                            .email("officer_mgmt@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(officerRole))
                            .build();
                    return userRepository.save(u);
                });

        LandOwner owner = LandOwner.builder()
                .fullName("Bhargav Reddy")
                .guardianName("Siva Reddy")
                .contactNumber("9876501234")
                .email("bhargav@test.com")
                .address("H.No 4-5/2, Nizampet, Hyderabad")
                .idType(IdType.AADHAAR)
                .idNumberMasked("XXXXXXXX3456")
                .build();
        owner = landOwnerRepository.save(owner);

        testRecord = LandRecord.builder()
                .landId("LR-TEST-MGMT-01")
                .surveyNumber("202")
                .subdivisionNumber("3C")
                .landType(LandType.RESIDENTIAL)
                .totalArea(new BigDecimal("2000.0000"))
                .areaUnit(AreaUnit.SQ_FEET)
                .propertyDescription("Residential plot in gated community")
                .registrationDate(LocalDate.now())
                .village("Nizampet")
                .mandal("Bachupally")
                .district("Medchal")
                .state("Telangana")
                .postalCode("500090")
                .status(RecordStatus.ACTIVE)
                .isPublic(true)
                .currentOwner(owner)
                .registeredBy(officer)
                .build();
        testRecord = landRecordRepository.save(testRecord);
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER can list all records with search filters")
    void testListRecords() throws Exception {
        mockMvc.perform(get("/land/records")
                        .param("keyword", "Nizampet")
                        .param("district", "Medchal"))
                .andExpect(status().isOk())
                .andExpect(view().name("land/records"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attributeExists("districts"));
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("Officer can view details of an individual land record")
    void testViewRecordDetails() throws Exception {
        mockMvc.perform(get("/land/view/" + testRecord.getLandId()))
                .andExpect(status().isOk())
                .andExpect(view().name("land/view"))
                .andExpect(model().attributeExists("record"))
                .andExpect(model().attributeExists("documents"))
                .andExpect(model().attributeExists("history"));
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("Officer can access edit permitted metadata form")
    void testShowEditForm() throws Exception {
        mockMvc.perform(get("/land/edit/" + testRecord.getLandId()))
                .andExpect(status().isOk())
                .andExpect(view().name("land/edit"))
                .andExpect(model().attributeExists("record"))
                .andExpect(model().attributeExists("editDTO"));
    }

    @Test
    @WithMockUser(username = "test_officer_mgmt", roles = {"LAND_OFFICER"})
    @DisplayName("Officer can update permitted metadata and audit log is recorded")
    void testUpdatePermittedInfo() throws Exception {
        mockMvc.perform(post("/land/edit/" + testRecord.getLandId())
                        .param("propertyDescription", "Updated physical boundary north facing 40ft road")
                        .param("public", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/land/view/" + testRecord.getLandId()));

        LandRecord updated = landRecordRepository.findByLandId(testRecord.getLandId()).orElseThrow();
        assertEquals("Updated physical boundary north facing 40ft road", updated.getPropertyDescription());

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "LAND_RECORD_UPDATED".equals(l.getAction())));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    @DisplayName("SUPER_ADMIN can deactivate a land record with justification")
    void testSuperAdminCanDeactivateRecord() throws Exception {
        mockMvc.perform(post("/land/deactivate/" + testRecord.getLandId())
                        .param("reason", "Court litigation dispute order received")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/land/view/" + testRecord.getLandId()));

        LandRecord updated = landRecordRepository.findByLandId(testRecord.getLandId()).orElseThrow();
        assertEquals(RecordStatus.INACTIVE, updated.getStatus());

        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(logs.stream().anyMatch(l -> "LAND_RECORD_DEACTIVATED".equals(l.getAction())));
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER cannot deactivate a land record (HTTP 403 Forbidden)")
    void testOfficerCannotDeactivateRecord() throws Exception {
        mockMvc.perform(post("/land/deactivate/" + testRecord.getLandId())
                        .param("reason", "Attempt by officer")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
