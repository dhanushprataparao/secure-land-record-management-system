package com.slrms.controller;

import com.slrms.dto.DocumentUploadDTO;
import com.slrms.entity.DocumentType;
import com.slrms.entity.LandDocument;
import com.slrms.entity.LandRecord;
import com.slrms.entity.User;
import com.slrms.repository.LandDocumentRepository;
import com.slrms.repository.UserRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.AuditService;
import com.slrms.service.FileStorageService;
import com.slrms.service.LandService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final LandDocumentRepository landDocumentRepository;
    private final FileStorageService fileStorageService;
    private final LandService landService;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public DocumentController(LandDocumentRepository landDocumentRepository,
                              FileStorageService fileStorageService,
                              LandService landService,
                              UserRepository userRepository,
                              AuditService auditService) {
        this.landDocumentRepository = landDocumentRepository;
        this.fileStorageService = fileStorageService;
        this.landService = landService;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Authentication context is missing.");
        }
        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getUser();
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + authentication.getName()));
    }

    /**
     * List all legal documents in the repository with pagination.
     */
    @GetMapping
    public String listDocuments(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        Page<LandDocument> documents = landDocumentRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").descending()));

        model.addAttribute("documents", documents);
        model.addAttribute("documentTypes", DocumentType.values());
        model.addAttribute("uploadDTO", new DocumentUploadDTO());
        model.addAttribute("pageTitle", "Document Management Registry");
        model.addAttribute("activeMenu", "documents");

        return "documents/list";
    }

    /**
     * Authorized file download endpoint with secure HTTP headers.
     */
    @GetMapping("/download/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER', 'APPROVING_OFFICER')")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id, Authentication authentication) throws IOException {
        LandDocument document = landDocumentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + id));

        Resource resource = fileStorageService.loadAsResource(document.getFileName());

        // Audit log document download
        User user = resolveUser(authentication);
        auditService.log(user, "DOCUMENT_DOWNLOADED", "DOCUMENT", document.getId().toString(),
                "Downloaded document '" + document.getDocumentName() + "' for Land " + document.getLandRecord().getLandId());

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (document.getContentType() != null) {
            try {
                mediaType = MediaType.parseMediaType(document.getContentType());
            } catch (Exception ignored) {}
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getDocumentName() + "\"")
                .body(resource);
    }

    /**
     * Upload an additional supporting document to an existing land record.
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'LAND_OFFICER')")
    public String uploadDocument(
            @Valid @ModelAttribute("uploadDTO") DocumentUploadDTO uploadDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (uploadDTO.getFile() == null || uploadDTO.getFile().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a file to upload.");
            return "redirect:/documents";
        }

        LandRecord record = landService.findByLandId(uploadDTO.getLandId()).orElse(null);
        if (record == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Land record not found with ID: " + uploadDTO.getLandId());
            return "redirect:/documents";
        }

        try {
            User officer = resolveUser(authentication);
            FileStorageService.StoredFile stored = fileStorageService.store(uploadDTO.getFile());

            LandDocument document = LandDocument.builder()
                    .documentName(uploadDTO.getDocumentName().trim())
                    .fileName(stored.storedFilename())
                    .filePath(stored.storedFilename())
                    .contentType(stored.contentType())
                    .fileSize(stored.size())
                    .documentType(uploadDTO.getDocumentType())
                    .sha256Hash(stored.sha256Hash())
                    .landRecord(record)
                    .uploadedBy(officer)
                    .build();

            landDocumentRepository.save(document);

            auditService.log(officer, "DOCUMENT_UPLOADED", "DOCUMENT", document.getId().toString(),
                    "Uploaded " + document.getDocumentType().getDisplayName() + " for Land " + record.getLandId());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Document '" + document.getDocumentName() + "' successfully uploaded and attached to Land " + record.getLandId() + ".");
        } catch (IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Upload failed: " + e.getMessage());
        }

        return "redirect:/documents";
    }

    /**
     * Delete document (Controlled process: Restricted to SUPER_ADMIN only).
     */
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String deleteDocument(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        LandDocument document = landDocumentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + id));

        if (reason == null || reason.trim().length() < 5) {
            redirectAttributes.addFlashAttribute("errorMessage", "A valid deletion justification reason is mandatory.");
            return "redirect:/documents";
        }

        User admin = resolveUser(authentication);

        try {
            // Delete file from disk
            fileStorageService.delete(document.getFileName());

            // Remove database entity
            landDocumentRepository.delete(document);

            auditService.log(admin, "DOCUMENT_DELETED", "DOCUMENT", document.getId().toString(),
                    "Deleted document '" + document.getDocumentName() + "' from Land " + document.getLandRecord().getLandId() + ". Reason: " + reason.trim(),
                    "fileName=" + document.getFileName() + ", sha256=" + document.getSha256Hash(), null, null);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Document '" + document.getDocumentName() + "' deleted successfully.");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "File deletion failed: " + e.getMessage());
        }

        return "redirect:/documents";
    }
}
