package com.slrms.dto;

import com.slrms.entity.IdType;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

public class TransferRequestDTO {

    @NotBlank(message = "Land ID is required.")
    private String landId;

    // --- Proposed New Owner Information ---
    @NotBlank(message = "New owner legal full name is required.")
    @Size(max = 150, message = "Full name cannot exceed 150 characters.")
    private String newOwnerFullName;

    @NotBlank(message = "Parent/Guardian name is required.")
    @Size(max = 150, message = "Guardian name cannot exceed 150 characters.")
    private String newGuardianName;

    @NotBlank(message = "Contact phone number is required.")
    @Pattern(regexp = "^[+]?[0-9\\s-]{10,15}$", message = "Please enter a valid 10-15 digit phone number.")
    private String newContactNumber;

    @Email(message = "Please enter a valid email address.")
    @Size(max = 100, message = "Email cannot exceed 100 characters.")
    private String newEmail;

    @NotBlank(message = "Residential address is required.")
    @Size(max = 500, message = "Address cannot exceed 500 characters.")
    private String newAddress;

    @NotNull(message = "Identification document type is required.")
    private IdType newIdType;

    @NotBlank(message = "Identification number is required.")
    @Size(min = 4, max = 50, message = "ID number must be between 4 and 50 characters.")
    private String newIdNumber;

    @NotBlank(message = "Transfer reason / legal justification is required.")
    @Size(min = 5, max = 1000, message = "Reason must be between 5 and 1000 characters.")
    private String transferReason;

    private MultipartFile transferDeedFile;

    public TransferRequestDTO() {}

    // Getters and Setters
    public String getLandId() { return landId; }
    public void setLandId(String landId) { this.landId = landId; }

    public String getNewOwnerFullName() { return newOwnerFullName; }
    public void setNewOwnerFullName(String newOwnerFullName) { this.newOwnerFullName = newOwnerFullName; }

    public String getNewGuardianName() { return newGuardianName; }
    public void setNewGuardianName(String newGuardianName) { this.newGuardianName = newGuardianName; }

    public String getNewContactNumber() { return newContactNumber; }
    public void setNewContactNumber(String newContactNumber) { this.newContactNumber = newContactNumber; }

    public String getNewEmail() { return newEmail; }
    public void setNewEmail(String newEmail) { this.newEmail = newEmail; }

    public String getNewAddress() { return newAddress; }
    public void setNewAddress(String newAddress) { this.newAddress = newAddress; }

    public IdType getNewIdType() { return newIdType; }
    public void setNewIdType(IdType newIdType) { this.newIdType = newIdType; }

    public String getNewIdNumber() { return newIdNumber; }
    public void setNewIdNumber(String newIdNumber) { this.newIdNumber = newIdNumber; }

    public String getTransferReason() { return transferReason; }
    public void setTransferReason(String transferReason) { this.transferReason = transferReason; }

    public MultipartFile getTransferDeedFile() { return transferDeedFile; }
    public void setTransferDeedFile(MultipartFile transferDeedFile) { this.transferDeedFile = transferDeedFile; }
}
