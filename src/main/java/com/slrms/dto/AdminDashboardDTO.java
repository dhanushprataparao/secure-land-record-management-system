package com.slrms.dto;

import com.slrms.entity.LandRecord;
import com.slrms.entity.TransferRequest;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardDTO {

    private long totalLandRecords;
    private long totalLandOwners;
    private long totalUsers;
    private long pendingTransfers;
    private long approvedTransfers;
    private long rejectedTransfers;

    private List<LandRecord> recentRecords = new ArrayList<>();
    private List<TransferRequest> recentTransfers = new ArrayList<>();

    // Chart.js data: Monthly Registrations Trend
    private List<String> monthlyLabels = new ArrayList<>();
    private List<Long> monthlyData = new ArrayList<>();

    // Chart.js data: District Distribution
    private List<String> districtLabels = new ArrayList<>();
    private List<Long> districtData = new ArrayList<>();

    // Chart.js data: Land Type Distribution
    private List<String> landTypeLabels = new ArrayList<>();
    private List<Long> landTypeData = new ArrayList<>();

    public AdminDashboardDTO() {}

    public long getTotalLandRecords() {
        return totalLandRecords;
    }

    public void setTotalLandRecords(long totalLandRecords) {
        this.totalLandRecords = totalLandRecords;
    }

    public long getTotalLandOwners() {
        return totalLandOwners;
    }

    public void setTotalLandOwners(long totalLandOwners) {
        this.totalLandOwners = totalLandOwners;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getPendingTransfers() {
        return pendingTransfers;
    }

    public void setPendingTransfers(long pendingTransfers) {
        this.pendingTransfers = pendingTransfers;
    }

    public long getApprovedTransfers() {
        return approvedTransfers;
    }

    public void setApprovedTransfers(long approvedTransfers) {
        this.approvedTransfers = approvedTransfers;
    }

    public long getRejectedTransfers() {
        return rejectedTransfers;
    }

    public void setRejectedTransfers(long rejectedTransfers) {
        this.rejectedTransfers = rejectedTransfers;
    }

    public List<LandRecord> getRecentRecords() {
        return recentRecords;
    }

    public void setRecentRecords(List<LandRecord> recentRecords) {
        this.recentRecords = recentRecords;
    }

    public List<TransferRequest> getRecentTransfers() {
        return recentTransfers;
    }

    public void setRecentTransfers(List<TransferRequest> recentTransfers) {
        this.recentTransfers = recentTransfers;
    }

    public List<String> getMonthlyLabels() {
        return monthlyLabels;
    }

    public void setMonthlyLabels(List<String> monthlyLabels) {
        this.monthlyLabels = monthlyLabels;
    }

    public List<Long> getMonthlyData() {
        return monthlyData;
    }

    public void setMonthlyData(List<Long> monthlyData) {
        this.monthlyData = monthlyData;
    }

    public List<String> getDistrictLabels() {
        return districtLabels;
    }

    public void setDistrictLabels(List<String> districtLabels) {
        this.districtLabels = districtLabels;
    }

    public List<Long> getDistrictData() {
        return districtData;
    }

    public void setDistrictData(List<Long> districtData) {
        this.districtData = districtData;
    }

    public List<String> getLandTypeLabels() {
        return landTypeLabels;
    }

    public void setLandTypeLabels(List<String> landTypeLabels) {
        this.landTypeLabels = landTypeLabels;
    }

    public List<Long> getLandTypeData() {
        return landTypeData;
    }

    public void setLandTypeData(List<Long> landTypeData) {
        this.landTypeData = landTypeData;
    }
}
