package com.slrms;

import com.slrms.entity.*;
import com.slrms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class DashboardAndReportsTests {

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
    private TransferRequestRepository transferRequestRepository;

    private User adminUser;
    private User officerUser;
    private User approverUser;
    private LandRecord testRecord;

    @BeforeEach
    void setUp() {
        Role superAdminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Super Admin")));
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));
        Role approverRole = roleRepository.findByName("ROLE_APPROVING_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_APPROVING_OFFICER", "Approver")));

        adminUser = userRepository.findByUsername("admin_dash")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("admin_dash")
                        .password("hashed_pwd")
                        .fullName("Admin Dash")
                        .email("admin_dash@slrms.gov")
                        .roles(Set.of(superAdminRole))
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));

        officerUser = userRepository.findByUsername("officer_dash")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("officer_dash")
                        .password("hashed_pwd")
                        .fullName("Officer Dash")
                        .email("officer_dash@slrms.gov")
                        .roles(Set.of(officerRole))
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));

        approverUser = userRepository.findByUsername("approver_dash")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("approver_dash")
                        .password("hashed_pwd")
                        .fullName("Approver Dash")
                        .email("approver_dash@slrms.gov")
                        .roles(Set.of(approverRole))
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));

        LandOwner owner = landOwnerRepository.save(LandOwner.builder()
                .fullName("Rajesh Kumar")
                .guardianName("Ramesh Kumar")
                .contactNumber("9876543210")
                .email("rajesh@example.com")
                .idType(IdType.AADHAAR)
                .idNumberMasked("XXXXXXXX1234")
                .address("1-2-3 Banjara Hills, Hyderabad")
                .build());

        testRecord = landRecordRepository.save(LandRecord.builder()
                .landId("LR-2026-99001")
                .surveyNumber("99/A")
                .subdivisionNumber("1")
                .landType(LandType.RESIDENTIAL)
                .totalArea(new BigDecimal("500.00"))
                .areaUnit(AreaUnit.SQ_YARDS)
                .propertyDescription("Residential plot in prime sector")
                .village("Madhapur")
                .mandal("Serilingampally")
                .district("Rangareddy")
                .state("Telangana")
                .postalCode("500081")
                .registrationDate(LocalDate.now())
                .status(RecordStatus.ACTIVE)
                .currentOwner(owner)
                .registeredBy(officerUser)
                .isPublic(true)
                .build());
    }

    @Test
    @DisplayName("Admin dashboard should return 200 and dynamic stats for Super Admin")
    @WithMockUser(username = "admin_dash", roles = {"SUPER_ADMIN"})
    void testAdminDashboardAccessBySuperAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("stats"))
                .andExpect(model().attribute("activeMenu", "dashboard"));
    }

    @Test
    @DisplayName("Admin dashboard should return 403 Forbidden for Land Officer")
    @WithMockUser(username = "officer_dash", roles = {"LAND_OFFICER"})
    void testAdminDashboardForbiddenForOfficer() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Officer dashboard should return 200 for Land Officer")
    @WithMockUser(username = "officer_dash", roles = {"LAND_OFFICER"})
    void testOfficerDashboardAccessByOfficer() throws Exception {
        mockMvc.perform(get("/officer/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("officer/dashboard"))
                .andExpect(model().attributeExists("stats"))
                .andExpect(model().attribute("activeMenu", "officer-dashboard"));
    }

    @Test
    @DisplayName("Approvals dashboard should return 200 for Approving Officer")
    @WithMockUser(username = "approver_dash", roles = {"APPROVING_OFFICER"})
    void testApprovalsDashboardAccessByApprover() throws Exception {
        mockMvc.perform(get("/approvals/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("approvals/dashboard"))
                .andExpect(model().attributeExists("stats"))
                .andExpect(model().attribute("activeMenu", "approval-dashboard"));
    }

    @Test
    @DisplayName("Pending approvals queue should return 200 for Approving Officer")
    @WithMockUser(username = "approver_dash", roles = {"APPROVING_OFFICER"})
    void testPendingApprovalsQueue() throws Exception {
        mockMvc.perform(get("/approvals/pending"))
                .andExpect(status().isOk())
                .andExpect(view().name("approvals/pending"))
                .andExpect(model().attributeExists("pendingList"))
                .andExpect(model().attribute("activeMenu", "pending-approvals"));
    }

    @Test
    @DisplayName("Reports index page should return 200 with land records data")
    @WithMockUser(username = "admin_dash", roles = {"SUPER_ADMIN"})
    void testReportsIndexPage() throws Exception {
        mockMvc.perform(get("/reports")
                        .param("reportType", "LAND_REGISTRATIONS")
                        .param("district", "Rangareddy"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/index"))
                .andExpect(model().attributeExists("landRecords"))
                .andExpect(model().attributeExists("districts"))
                .andExpect(model().attribute("activeMenu", "reports"));
    }

    @Test
    @DisplayName("Export CSV should stream valid text/csv data with attachment header")
    @WithMockUser(username = "admin_dash", roles = {"SUPER_ADMIN"})
    void testExportCsvGeneratesValidStreamingCsv() throws Exception {
        mockMvc.perform(get("/reports/export/csv")
                        .param("reportType", "LAND_REGISTRATIONS"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment; filename=\"SLRMS_Report_LAND_REGISTRATIONS_")))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(containsString("Land ID")))
                .andExpect(content().string(containsString("LR-2026-99001")));
    }

    @Test
    @DisplayName("Export PDF should stream valid application/pdf binary beginning with %PDF")
    @WithMockUser(username = "admin_dash", roles = {"SUPER_ADMIN"})
    void testExportPdfGeneratesValidPdfBytes() throws Exception {
        byte[] pdfBytes = mockMvc.perform(get("/reports/export/pdf")
                        .param("reportType", "LAND_REGISTRATIONS"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment; filename=\"SLRMS_Report_LAND_REGISTRATIONS_")))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();

        // PDF files always begin with magic bytes '%PDF'
        org.junit.jupiter.api.Assertions.assertTrue(pdfBytes.length > 100);
        String header = new String(pdfBytes, 0, 4);
        org.junit.jupiter.api.Assertions.assertEquals("%PDF", header);
    }
}
