package com.slrms.dto;

import com.slrms.entity.LandRecord;
import com.slrms.entity.TransferRequest;

import java.util.ArrayList;
import java.util.List;

public class OfficerDashboardDTO {

    private long myRegisteredRecordsCount;
    private long totalSystemRecords;
    private long mySubmittedTransfersCount;
    private long pendingTransfersCount;

    private List<LandRecord> myRecentRecords = new ArrayList<>();
    private List<TransferRequest> recentTransfers = new ArrayList<>();

    public OfficerDashboardDTO() {}

    public long getMyRegisteredRecordsCount() {
        return myRegisteredRecordsCount;
    }

    public void setMyRegisteredRecordsCount(long myRegisteredRecordsCount) {
        this.myRegisteredRecordsCount = myRegisteredRecordsCount;
    }

    public long getTotalSystemRecords() {
        return totalSystemRecords;
    }

    public void setTotalSystemRecords(long totalSystemRecords) {
        this.totalSystemRecords = totalSystemRecords;
    }

    public long getMySubmittedTransfersCount() {
        return mySubmittedTransfersCount;
    }

    public void setMySubmittedTransfersCount(long mySubmittedTransfersCount) {
        this.mySubmittedTransfersCount = mySubmittedTransfersCount;
    }

    public long getPendingTransfersCount() {
        return pendingTransfersCount;
    }

    public void setPendingTransfersCount(long pendingTransfersCount) {
        this.pendingTransfersCount = pendingTransfersCount;
    }

    public List<LandRecord> getMyRecentRecords() {
        return myRecentRecords;
    }

    public void setMyRecentRecords(List<LandRecord> myRecentRecords) {
        this.myRecentRecords = myRecentRecords;
    }

    public List<TransferRequest> getRecentTransfers() {
        return recentTransfers;
    }

    public void setRecentTransfers(List<TransferRequest> recentTransfers) {
        this.recentTransfers = recentTransfers;
    }
}
