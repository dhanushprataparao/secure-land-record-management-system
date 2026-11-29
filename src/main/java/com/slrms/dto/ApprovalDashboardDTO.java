package com.slrms.dto;

import com.slrms.entity.TransferRequest;

import java.util.ArrayList;
import java.util.List;

public class ApprovalDashboardDTO {

    private long pendingRequestsCount;
    private long approvedRequestsCount;
    private long rejectedRequestsCount;
    private long totalRequestsCount;

    private List<TransferRequest> pendingRequests = new ArrayList<>();

    public ApprovalDashboardDTO() {}

    public long getPendingRequestsCount() {
        return pendingRequestsCount;
    }

    public void setPendingRequestsCount(long pendingRequestsCount) {
        this.pendingRequestsCount = pendingRequestsCount;
    }

    public long getApprovedRequestsCount() {
        return approvedRequestsCount;
    }

    public void setApprovedRequestsCount(long approvedRequestsCount) {
        this.approvedRequestsCount = approvedRequestsCount;
    }

    public long getRejectedRequestsCount() {
        return rejectedRequestsCount;
    }

    public void setRejectedRequestsCount(long rejectedRequestsCount) {
        this.rejectedRequestsCount = rejectedRequestsCount;
    }

    public long getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public void setTotalRequestsCount(long totalRequestsCount) {
        this.totalRequestsCount = totalRequestsCount;
    }

    public List<TransferRequest> getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(List<TransferRequest> pendingRequests) {
        this.pendingRequests = pendingRequests;
    }
}
