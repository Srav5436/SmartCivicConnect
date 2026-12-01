package data;

public class ComplaintData {

    private int complaintId;
    private String complaintCode;
    private int citizenId;
    private String citizenName;
    private String category;
    private String description;
    private int locationId;
    private String areaName;
    private String landmark;
    private String priority;
    private String status;
    private int departmentId;
    private String departmentName;
    private String submittedAt;
    private boolean feedbackGiven;

    public ComplaintData() {
    }

    public ComplaintData(int complaintId, String complaintCode, int citizenId, String citizenName, String category, String description, int locationId, String areaName, String landmark, String priority, String status, int departmentId, String departmentName, String submittedAt, boolean feedbackGiven) {
        this.complaintId = complaintId;
        this.complaintCode = complaintCode;
        this.citizenId = citizenId;
        this.citizenName = citizenName;
        this.category = category;
        this.description = description;
        this.locationId = locationId;
        this.areaName = areaName;
        this.landmark = landmark;
        this.priority = priority;
        this.status = status;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.submittedAt = submittedAt;
        this.feedbackGiven = feedbackGiven;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getComplaintCode() {
        return complaintCode;
    }

    public void setComplaintCode(String complaintCode) {
        this.complaintCode = complaintCode;
    }

    public int getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(int citizenId) {
        this.citizenId = citizenId;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }

    public boolean isFeedbackGiven() {
        return feedbackGiven;
    }

    public void setFeedbackGiven(boolean feedbackGiven) {
        this.feedbackGiven = feedbackGiven;
    }
}
