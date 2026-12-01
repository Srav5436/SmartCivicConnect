package data;

public class HistoryData {

    private int historyId;
    private int complaintId;
    private String status;
    private String remarks;
    private int updatedBy;
    private String updatedByName;
    private String role;
    private String updatedAt;

    public HistoryData() {
    }

    public HistoryData(int historyId, int complaintId, String status, String remarks, int updatedBy, String updatedByName, String role, String updatedAt) {
        this.historyId = historyId;
        this.complaintId = complaintId;
        this.status = status;
        this.remarks = remarks;
        this.updatedBy = updatedBy;
        this.updatedByName = updatedByName;
        this.role = role;
        this.updatedAt = updatedAt;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public int getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(int updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
