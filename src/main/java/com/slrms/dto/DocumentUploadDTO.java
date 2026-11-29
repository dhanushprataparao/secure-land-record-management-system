package com.slrms.dto;

import com.slrms.entity.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class DocumentUploadDTO {

    @NotBlank(message = "Associated Land ID is required.")
    private String landId;

    @NotBlank(message = "Document title is required.")
    @Size(max = 255, message = "Title cannot exceed 255 characters.")
    private String documentName;

    @NotNull(message = "Document classification type is required.")
    private DocumentType documentType;

    private MultipartFile file;

    public DocumentUploadDTO() {}

    public String getLandId() { return landId; }
    public void setLandId(String landId) { this.landId = landId; }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }

    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
}
