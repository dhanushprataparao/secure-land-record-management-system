package com.slrms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "land_records")
public class LandRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "land_id", nullable = false, unique = true, length = 50)
    private String landId;

    @Column(name = "survey_number", nullable = false, length = 50)
    private String surveyNumber;

    @Column(name = "subdivision_number", nullable = false, length = 50)
    private String subdivisionNumber;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(name = "land_type", nullable = false, length = 50)
    private LandType landType;

    @Column(name = "total_area", nullable = false, precision = 12, scale = 4)
    private BigDecimal totalArea;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(name = "area_unit", nullable = false, length = 20)
    private AreaUnit areaUnit;

    @Column(name = "property_description", columnDefinition = "TEXT")
    private String propertyDescription;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    @Column(nullable = false, length = 100)
    private String village;

    @Column(nullable = false, length = 100)
    private String mandal;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private RecordStatus status = RecordStatus.ACTIVE;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_owner_id", nullable = false)
    private LandOwner currentOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "registered_by_user_id", nullable = false)
    private User registeredBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "landRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LandDocument> documents = new ArrayList<>();

    @OneToMany(mappedBy = "landRecord")
    private List<TransferRequest> transferRequests = new ArrayList<>();

    @OneToMany(mappedBy = "landRecord", cascade = CascadeType.ALL)
    private List<OwnershipHistory> ownershipHistories = new ArrayList<>();

    public LandRecord() {}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (registrationDate == null) {
            registrationDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLandId() { return landId; }
    public void setLandId(String landId) { this.landId = landId; }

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

    public RecordStatus getStatus() { return status; }
    public void setStatus(RecordStatus status) { this.status = status; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

    public LandOwner getCurrentOwner() { return currentOwner; }
    public void setCurrentOwner(LandOwner currentOwner) { this.currentOwner = currentOwner; }

    public User getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(User registeredBy) { this.registeredBy = registeredBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<LandDocument> getDocuments() { return documents; }
    public void setDocuments(List<LandDocument> documents) { this.documents = documents; }

    public List<TransferRequest> getTransferRequests() { return transferRequests; }
    public void setTransferRequests(List<TransferRequest> transferRequests) { this.transferRequests = transferRequests; }

    public List<OwnershipHistory> getOwnershipHistories() { return ownershipHistories; }
    public void setOwnershipHistories(List<OwnershipHistory> ownershipHistories) { this.ownershipHistories = ownershipHistories; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LandRecord that = (LandRecord) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final LandRecord r = new LandRecord();

        public Builder id(Long id) { r.id = id; return this; }
        public Builder landId(String landId) { r.landId = landId; return this; }
        public Builder surveyNumber(String surveyNumber) { r.surveyNumber = surveyNumber; return this; }
        public Builder subdivisionNumber(String subdivisionNumber) { r.subdivisionNumber = subdivisionNumber; return this; }
        public Builder landType(LandType landType) { r.landType = landType; return this; }
        public Builder totalArea(BigDecimal totalArea) { r.totalArea = totalArea; return this; }
        public Builder areaUnit(AreaUnit areaUnit) { r.areaUnit = areaUnit; return this; }
        public Builder propertyDescription(String desc) { r.propertyDescription = desc; return this; }
        public Builder registrationDate(LocalDate date) { r.registrationDate = date; return this; }
        public Builder village(String village) { r.village = village; return this; }
        public Builder mandal(String mandal) { r.mandal = mandal; return this; }
        public Builder district(String district) { r.district = district; return this; }
        public Builder state(String state) { r.state = state; return this; }
        public Builder postalCode(String postalCode) { r.postalCode = postalCode; return this; }
        public Builder status(RecordStatus status) { r.status = status; return this; }
        public Builder isPublic(boolean isPublic) { r.isPublic = isPublic; return this; }
        public Builder currentOwner(LandOwner owner) { r.currentOwner = owner; return this; }
        public Builder registeredBy(User user) { r.registeredBy = user; return this; }

        public LandRecord build() { return r; }
    }
}
