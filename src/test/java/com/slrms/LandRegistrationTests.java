package com.slrms;

import com.slrms.dto.LandRegistrationDTO;
import com.slrms.entity.*;
import com.slrms.repository.AuditLogRepository;
import com.slrms.repository.LandRecordRepository;
import com.slrms.repository.OwnershipHistoryRepository;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import com.slrms.service.LandService;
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
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LandRegistrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LandService landService;

    @Autowired
    private LandRecordRepository landRecordRepository;

    @Autowired
    private OwnershipHistoryRepository ownershipHistoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User officerUser;

    @BeforeEach
    void setUp() {
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));

        officerUser = userRepository.findByUsername("test_officer_reg")
                .orElseGet(() -> {
                    User u = User.builder()
                            .username("test_officer_reg")
                            .password("$2a$12$dummyPasswordHash")
                            .fullName("Test Officer Reg")
                            .email("officer_reg@test.com")
                            .enabled(true)
                            .accountNonLocked(true)
                            .roles(Set.of(officerRole))
                            .build();
                    return userRepository.save(u);
                });
    }

    @Test
    @WithMockUser(username = "officer1", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER can access the registration form")
    void testShowRegistrationFormAsOfficer() throws Exception {
        mockMvc.perform(get("/land/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("land/register"))
                .andExpect(model().attributeExists("landDTO"))
                .andExpect(model().attributeExists("landTypes"))
                .andExpect(model().attributeExists("areaUnits"))
                .andExpect(model().attributeExists("idTypes"));
    }

    @Test
    @WithMockUser(username = "citizen", roles = {"PUBLIC_USER"})
    @DisplayName("PUBLIC_USER cannot access registration form (HTTP 403)")
    void testRegistrationFormForbiddenForPublicUser() throws Exception {
        mockMvc.perform(get("/land/register"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Service registers land successfully with owner, history, and audit log")
    void testServiceRegistersLandSuccessfully() throws Exception {
        LandRegistrationDTO dto = new LandRegistrationDTO();
        dto.setSurveyNumber("505");
        dto.setSubdivisionNumber("1A");
        dto.setLandType(LandType.AGRICULTURAL);
        dto.setTotalArea(new BigDecimal("4.2500"));
        dto.setAreaUnit(AreaUnit.ACRES);
        dto.setVillage("Shamirpet");
        dto.setMandal("Shamirpet");
        dto.setDistrict("Medchal");
        dto.setState("Telangana");
        dto.setPostalCode("500078");
        dto.setPropertyDescription("Irrigated wetland parcel");
        dto.setRegistrationDate(LocalDate.now());
        dto.setOwnerFullName("Kiran Varma");
        dto.setGuardianName("Raju Varma");
        dto.setContactNumber("9123456780");
        dto.setEmail("kiran@test.com");
        dto.setAddress("Village Street 4, Shamirpet");
        dto.setIdType(IdType.AADHAAR);
        dto.setIdNumber("123456789012");

        MockMultipartFile mockDeed = new MockMultipartFile(
                "deedFile", "title_deed.pdf", "application/pdf", "Dummy PDF deed content".getBytes());
        dto.setDeedFile(mockDeed);

        LandRecord record = landService.registerLand(dto, officerUser);

        assertNotNull(record.getId());
        assertTrue(record.getLandId().startsWith("LR-"));
        assertEquals("505", record.getSurveyNumber());
        assertEquals("Kiran Varma", record.getCurrentOwner().getFullName());
        assertEquals("XXXXXXXX9012", record.getCurrentOwner().getIdNumberMasked(), "Aadhaar must be masked");

        // Verify initial ownership history is recorded
        List<OwnershipHistory> histories = ownershipHistoryRepository.findByLandRecordIdOrderByTransferDateDesc(record.getId());
        assertEquals(1, histories.size());
        assertEquals(record.getCurrentOwner().getId(), histories.get(0).getNewOwner().getId());

        // Verify audit log
        List<AuditLog> auditLogs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        assertTrue(auditLogs.stream().anyMatch(l -> "LAND_REGISTRATION".equals(l.getAction())));
    }

    @Test
    @DisplayName("Duplicate survey number registration in same village is rejected")
    void testDuplicateSurveyRejection() {
        LandRegistrationDTO dto1 = new LandRegistrationDTO();
        dto1.setSurveyNumber("777");
        dto1.setSubdivisionNumber("2B");
        dto1.setLandType(LandType.RESIDENTIAL);
        dto1.setTotalArea(new BigDecimal("1500"));
        dto1.setAreaUnit(AreaUnit.SQ_FEET);
        dto1.setVillage("Gachibowli");
        dto1.setMandal("Serilingampally");
        dto1.setDistrict("Rangareddy");
        dto1.setState("Telangana");
        dto1.setPostalCode("500032");
        dto1.setOwnerFullName("Sunil Rao");
        dto1.setGuardianName("Anand Rao");
        dto1.setContactNumber("9988776655");
        dto1.setAddress("Plot 55, Gachibowli");
        dto1.setIdType(IdType.PAN);
        dto1.setIdNumber("ABCDE1234F");

        assertDoesNotThrow(() -> landService.registerLand(dto1, officerUser));

        // Try registering again with exact same survey, subdivision, and village
        LandRegistrationDTO dto2 = new LandRegistrationDTO();
        dto2.setSurveyNumber("777");
        dto2.setSubdivisionNumber("2B");
        dto2.setLandType(LandType.RESIDENTIAL);
        dto2.setTotalArea(new BigDecimal("1500"));
        dto2.setAreaUnit(AreaUnit.SQ_FEET);
        dto2.setVillage("Gachibowli");
        dto2.setMandal("Serilingampally");
        dto2.setDistrict("Rangareddy");
        dto2.setState("Telangana");
        dto2.setPostalCode("500032");
        dto2.setOwnerFullName("Different Person");
        dto2.setGuardianName("Father");
        dto2.setContactNumber("9988776655");
        dto2.setAddress("Plot 55");
        dto2.setIdType(IdType.PAN);
        dto2.setIdNumber("XYZAB9876C");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> landService.registerLand(dto2, officerUser));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @WithMockUser(username = "test_officer_reg", roles = {"LAND_OFFICER"})
    @DisplayName("Controller rejects submission with missing deed file")
    void testControllerRejectsMissingDeedFile() throws Exception {
        mockMvc.perform(multipart("/land/register")
                        .param("surveyNumber", "888")
                        .param("subdivisionNumber", "1")
                        .param("landType", "AGRICULTURAL")
                        .param("totalArea", "2.0")
                        .param("areaUnit", "ACRES")
                        .param("village", "Test Village")
                        .param("mandal", "Test Mandal")
                        .param("district", "Test District")
                        .param("state", "Telangana")
                        .param("postalCode", "500001")
                        .param("ownerFullName", "Test Owner")
                        .param("guardianName", "Guardian")
                        .param("contactNumber", "9876543210")
                        .param("address", "Address")
                        .param("idType", "AADHAAR")
                        .param("idNumber", "123456789012")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("land/register"))
                .andExpect(model().hasErrors());
    }
}
