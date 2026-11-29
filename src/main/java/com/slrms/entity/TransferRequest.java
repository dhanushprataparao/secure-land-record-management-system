package com.slrms.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "transfer_requests")
public class TransferRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_number", nullable = false, unique = true, length = 50)
    private String requestNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "land_record_id", nullable = false)
    private LandRecord landRecord;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_owner_id", nullable = false)
    private LandOwner currentOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "new_owner_id", nullable = false)
    private LandOwner newOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requested_by_user_id", nullable = false)
    private User requestedBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TransferStatus status = TransferStatus.PENDING;

    @Column(name = "transfer_reason", columnDefinition = "TEXT")
    private String transferReason;

    @Column(name = "review_remarks", columnDefinition = "TEXT")
    private String reviewRemarks;

    @Column(name = "request_date", updatable = false)
    private LocalDateTime requestDate;

    @Column(name = "review_date")
    private LocalDateTime reviewDate;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public TransferRequest() {}

    @PrePersist
    protected void onCreate() {
        requestDate = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public LandRecord getLandRecord() { return landRecord; }
    public void setLandRecord(LandRecord landRecord) { this.landRecord = landRecord; }

    public LandOwner getCurrentOwner() { return currentOwner; }
    public void setCurrentOwner(LandOwner currentOwner) { this.currentOwner = currentOwner; }

    public LandOwner getNewOwner() { return newOwner; }
    public void setNewOwner(LandOwner newOwner) { this.newOwner = newOwner; }

    public User getRequestedBy() { return requestedBy; }
    public void setRequestedBy(User requestedBy) { this.requestedBy = requestedBy; }

    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }

    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }

    public String getTransferReason() { return transferReason; }
    public void setTransferReason(String transferReason) { this.transferReason = transferReason; }

    public String getReviewRemarks() { return reviewRemarks; }
    public void setReviewRemarks(String reviewRemarks) { this.reviewRemarks = reviewRemarks; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public LocalDateTime getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDateTime reviewDate) { this.reviewDate = reviewDate; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransferRequest that = (TransferRequest) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final TransferRequest tr = new TransferRequest();

        public Builder id(Long id) { tr.id = id; return this; }
        public Builder requestNumber(String num) { tr.requestNumber = num; return this; }
        public Builder landRecord(LandRecord lr) { tr.landRecord = lr; return this; }
        public Builder currentOwner(LandOwner owner) { tr.currentOwner = owner; return this; }
        public Builder newOwner(LandOwner owner) { tr.newOwner = owner; return this; }
        public Builder requestedBy(User user) { tr.requestedBy = user; return this; }
        public Builder reviewedBy(User user) { tr.reviewedBy = user; return this; }
        public Builder status(TransferStatus status) { tr.status = status; return this; }
        public Builder transferReason(String reason) { tr.transferReason = reason; return this; }
        public Builder reviewRemarks(String remarks) { tr.reviewRemarks = remarks; return this; }

        public TransferRequest build() { return tr; }
    }
}
