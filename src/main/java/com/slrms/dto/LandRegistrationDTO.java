package com.slrms.dto;

import com.slrms.entity.AreaUnit;
import com.slrms.entity.IdType;
import com.slrms.entity.LandType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LandRegistrationDTO {

    // --- Land Information ---
    @NotBlank(message = "Survey number is required.")
    @Size(max = 50, message = "Survey number cannot exceed 50 characters.")
    private String surveyNumber;

    @NotBlank(message = "Subdivision number is required.")
    @Size(max = 50, message = "Subdivision number cannot exceed 50 characters.")
    private String subdivisionNumber;

    @NotNull(message = "Land type must be selected.")
    private LandType landType;

    @NotNull(message = "Total area is required.")
    @DecimalMin(value = "0.0001", message = "Total area must be greater than zero.")
    private BigDecimal totalArea;

    @NotNull(message = "Area unit must be selected.")
    private AreaUnit areaUnit;

    @Size(max = 1000, message = "Property description cannot exceed 1000 characters.")
    private String propertyDescription;

    @NotNull(message = "Registration date is required.")
    @PastOrPresent(message = "Registration date cannot be in the future.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDate = LocalDate.now();

    @NotBlank(message = "Village name is required.")
    @Size(max = 100, message = "Village name cannot exceed 100 characters.")
    private String village;

    @NotBlank(message = "Mandal/Taluk name is required.")
    @Size(max = 100, message = "Mandal name cannot exceed 100 characters.")
    private String mandal;

    @NotBlank(message = "District name is required.")
    @Size(max = 100, message = "District name cannot exceed 100 characters.")
    private String district;

    @NotBlank(message = "State name is required.")
    @Size(max = 100, message = "State name cannot exceed 100 characters.")
    private String state = "Telangana";

    @NotBlank(message = "Postal code is required.")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Postal code must be a valid 6-digit PIN code.")
    private String postalCode;

    private boolean isPublic = true;

    // --- Owner Information ---
    @NotBlank(message = "Owner full name is required.")
    @Size(max = 150, message = "Owner name cannot exceed 150 characters.")
    private String ownerFullName;

    @NotBlank(message = "Parent/Guardian name is required.")
    @Size(max = 150, message = "Guardian name cannot exceed 150 characters.")
    private String guardianName;

    @NotBlank(message = "Contact phone number is required.")
    @Pattern(regexp = "^[+]?[0-9\\s-]{10,15}$", message = "Please enter a valid 10-15 digit phone number.")
    private String contactNumber;

    @Email(message = "Please enter a valid email address.")
    @Size(max = 100, message = "Email cannot exceed 100 characters.")
    private String email;

    @NotBlank(message = "Permanent address is required.")
    @Size(max = 500, message = "Address cannot exceed 500 characters.")
    private String address;

    @NotNull(message = "Identification document type is required.")
    private IdType idType;

    @NotBlank(message = "Identification number is required.")
    @Size(min = 4, max = 50, message = "ID number must be between 4 and 50 characters.")
    private String idNumber;

    // --- Uploaded Document Files ---
    private MultipartFile deedFile;
    private MultipartFile ownershipProofFile;
    private MultipartFile identityProofFile;

    public LandRegistrationDTO() {}

    // Getters and Setters
    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String surveyNumber) { this.surveyNumber = surveyNumber; }

    public String getSubdivisionNumber() { return subdivisionNumber; }
    public void setSubdivisionNumber(String subdivisionNumber) { this.subdivisionNumber = subdivisionNumber; }

    public LandType getLandType() { return landType; }
    public void setLandType(LandType landType) { this.landType = landType; }

    public BigDecimal getTotalArea() { return totalArea; }
    public void setTotalArea(BigDecimal totalArea) { this.totalArea = totalArea; }

    public AreaUnit getAreaUnit() { return areaUnit; }
    public void setAreaUnit(AreaUnit areaUnit) { this.areaUnit = areaUnit; }

    public String getPropertyDescription() { return propertyDescription; }
    public void setPropertyDescription(String propertyDescription) { this.propertyDescription = propertyDescription; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public String getMandal() { return mandal; }
    public void setMandal(String mandal) { this.mandal = mandal; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean aPublic) { isPublic = aPublic; }

    public String getOwnerFullName() { return ownerFullName; }
    public void setOwnerFullName(String ownerFullName) { this.ownerFullName = ownerFullName; }

    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public IdType getIdType() { return idType; }
    public void setIdType(IdType idType) { this.idType = idType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public MultipartFile getDeedFile() { return deedFile; }
    public void setDeedFile(MultipartFile deedFile) { this.deedFile = deedFile; }

    public MultipartFile getOwnershipProofFile() { return ownershipProofFile; }
    public void setOwnershipProofFile(MultipartFile ownershipProofFile) { this.ownershipProofFile = ownershipProofFile; }

    public MultipartFile getIdentityProofFile() { return identityProofFile; }
    public void setIdentityProofFile(MultipartFile identityProofFile) { this.identityProofFile = identityProofFile; }
}
