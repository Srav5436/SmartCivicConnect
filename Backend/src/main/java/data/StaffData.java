package data;

public class StaffData {

    private int staffId;
    private int userId;
    private int departmentId;
    private String fullName;
    private String email;
    private String departmentName;
    private String phone;
    private String designation;

    public StaffData() {
    }

    public StaffData(int staffId, int userId, int departmentId, String fullName, String email, String departmentName, String phone, String designation) {
        this.staffId = staffId;
        this.userId = userId;
        this.departmentId = departmentId;
        this.fullName = fullName;
        this.email = email;
        this.departmentName = departmentName;
        this.phone = phone;
        this.designation = designation;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }
}
