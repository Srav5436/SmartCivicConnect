package data;

/** One assignment of a complaint to a department. */
public class AssignmentData {

    private int assignmentId;
    private int complaintId;
    private int departmentId;
    private int assignedBy;
    private String assignedAt;
    private String remarks;

    // empty constructor
    public AssignmentData() {
    }

    // constructor with all variables
    public AssignmentData(int assignmentId, int complaintId, int departmentId, int assignedBy, String assignedAt, String remarks) {
        this.assignmentId = assignmentId;
        this.complaintId = complaintId;
        this.departmentId = departmentId;
        this.assignedBy = assignedBy;
        this.assignedAt = assignedAt;
        this.remarks = remarks;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public int getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(int assignedBy) {
        this.assignedBy = assignedBy;
    }

    public String getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(String assignedAt) {
        this.assignedAt = assignedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
