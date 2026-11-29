package com.slrms.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ownership_history")
public class OwnershipHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "land_record_id", nullable = false)
    private LandRecord landRecord;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "previous_owner_id", nullable = false)
    private LandOwner previousOwner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "new_owner_id", nullable = false)
    private LandOwner newOwner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_request_id")
    private TransferRequest transferRequest;

    @Column(name = "transfer_date", nullable = false)
    private LocalDateTime transferDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approved_by_user_id", nullable = false)
    private User approvedBy;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "blockchain_hash", length = 64)
    private String blockchainHash;

    public OwnershipHistory() {}

    @PrePersist
    protected void onCreate() {
        if (transferDate == null) {
            transferDate = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LandRecord getLandRecord() { return landRecord; }
    public void setLandRecord(LandRecord landRecord) { this.landRecord = landRecord; }

    public LandOwner getPreviousOwner() { return previousOwner; }
    public void setPreviousOwner(LandOwner previousOwner) { this.previousOwner = previousOwner; }

    public LandOwner getNewOwner() { return newOwner; }
    public void setNewOwner(LandOwner newOwner) { this.newOwner = newOwner; }

    public TransferRequest getTransferRequest() { return transferRequest; }
    public void setTransferRequest(TransferRequest transferRequest) { this.transferRequest = transferRequest; }

    public LocalDateTime getTransferDate() { return transferDate; }
    public void setTransferDate(LocalDateTime transferDate) { this.transferDate = transferDate; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getBlockchainHash() { return blockchainHash; }
    public void setBlockchainHash(String blockchainHash) { this.blockchainHash = blockchainHash; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OwnershipHistory that = (OwnershipHistory) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final OwnershipHistory oh = new OwnershipHistory();

        public Builder id(Long id) { oh.id = id; return this; }
        public Builder landRecord(LandRecord lr) { oh.landRecord = lr; return this; }
        public Builder previousOwner(LandOwner prev) { oh.previousOwner = prev; return this; }
        public Builder newOwner(LandOwner next) { oh.newOwner = next; return this; }
        public Builder transferRequest(TransferRequest tr) { oh.transferRequest = tr; return this; }
        public Builder transferDate(LocalDateTime dt) { oh.transferDate = dt; return this; }
        public Builder approvedBy(User user) { oh.approvedBy = user; return this; }
        public Builder remarks(String remarks) { oh.remarks = remarks; return this; }
        public Builder blockchainHash(String hash) { oh.blockchainHash = hash; return this; }

        public OwnershipHistory build() { return oh; }
    }
}
