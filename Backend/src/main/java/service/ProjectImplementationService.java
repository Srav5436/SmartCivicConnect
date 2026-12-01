package service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import data.CitizenData;
import data.ComplaintData;
import data.DepartmentData;
import data.FeedbackData;
import data.HistoryData;
import data.ImageData;
import data.LocationData;
import data.StaffData;
import data.UserData;
import design.ProjectDesign;

public class ProjectImplementationService implements ProjectDesign {

    // ---------------------------------------------------------------
    // Database connection
    // ---------------------------------------------------------------
	public static Connection getConn() {

	    Connection con = null;

	    try {

	        Class.forName("com.mysql.cj.jdbc.Driver");

	        String url = System.getenv("DB_URL");
		String username = System.getenv("DB_USER");
		String password = System.getenv("DB_PASSWORD");
	        con = DriverManager.getConnection(url, username, password);

	    } catch (Exception e) {

	        e.printStackTrace();

	    }

	    return con;
	}


    // ---------------------------------------------------------------
    // The one query used to read complaints everywhere.
    // It joins the LATEST assignment of each complaint (see the rule in the project brief).
    // Each method adds its own WHERE and ORDER BY after this text.
    // ---------------------------------------------------------------
    private static final String COMPLAINT_SELECT =
        "SELECT c.complaint_id, c.complaint_code, c.citizen_id, c.category, c.description, "
        + "c.location_id, c.landmark, c.priority, c.status, c.submitted_at, "
        + "u.full_name AS citizen_name, l.area_name, d.department_id, d.department_name, "
        + "(SELECT COUNT(*) FROM feedback f WHERE f.complaint_id = c.complaint_id) AS feedback_count "
        + "FROM complaints c "
        + "JOIN citizens ci ON c.citizen_id = ci.citizen_id "
        + "JOIN users u ON ci.user_id = u.user_id "
        + "LEFT JOIN locations l ON c.location_id = l.location_id "
        + "LEFT JOIN assignments a ON a.assignment_id = ( "
        + "    SELECT a2.assignment_id FROM assignments a2 "
        + "    WHERE a2.complaint_id = c.complaint_id "
        + "    ORDER BY a2.assigned_at DESC, a2.assignment_id DESC "
        + "    LIMIT 1 ) "
        + "LEFT JOIN departments d ON a.department_id = d.department_id";

    // ---------------------------------------------------------------
    // Small private helper methods
    // ---------------------------------------------------------------
    private void closeConnection(Connection con) {
        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void rollbackConnection(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean emailExists(Connection con, String email) throws SQLException {
        PreparedStatement ps = con.prepareStatement("SELECT user_id FROM users WHERE email = ?");
        ps.setString(1, email);
        ResultSet rs = ps.executeQuery();
        boolean found = rs.next();
        rs.close();
        ps.close();
        return found;
    }

    // inserts one row in complaint_history (updated_by is users.user_id)
    private void insertHistory(Connection con, int complaintId, String status, String remarks, int userId)
            throws SQLException {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO complaint_history (complaint_id, status, remarks, updated_by) VALUES (?, ?, ?, ?)");
        ps.setInt(1, complaintId);
        ps.setString(2, status);
        ps.setString(3, remarks);
        ps.setInt(4, userId);
        ps.executeUpdate();
        ps.close();
    }

    // converts one row of COMPLAINT_SELECT into a ComplaintData object
    private ComplaintData readComplaint(ResultSet rs) throws SQLException {
        ComplaintData complaint = new ComplaintData();
        complaint.setComplaintId(rs.getInt("complaint_id"));
        complaint.setComplaintCode(rs.getString("complaint_code"));
        complaint.setCitizenId(rs.getInt("citizen_id"));
        complaint.setCitizenName(rs.getString("citizen_name"));
        complaint.setCategory(rs.getString("category"));
        complaint.setDescription(rs.getString("description"));
        complaint.setLocationId(rs.getInt("location_id"));
        complaint.setAreaName(rs.getString("area_name"));
        complaint.setLandmark(rs.getString("landmark"));
        complaint.setPriority(rs.getString("priority"));
        complaint.setStatus(rs.getString("status"));
        complaint.setDepartmentId(rs.getInt("department_id"));
        complaint.setDepartmentName(rs.getString("department_name"));
        complaint.setSubmittedAt(rs.getString("submitted_at"));
        complaint.setFeedbackGiven(rs.getInt("feedback_count") > 0);
        return complaint;
    }

    // runs COMPLAINT_SELECT + the given ending, with at most one int parameter or one String parameter
    private ArrayList<ComplaintData> readComplaintList(String ending, int intValue, String textValue,
            boolean useInt, boolean useText) {
        ArrayList<ComplaintData> list = new ArrayList<ComplaintData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(COMPLAINT_SELECT + " " + ending);
            if (useInt) {
                ps.setInt(1, intValue);
            }
            if (useText) {
                ps.setString(1, textValue);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readComplaint(rs));
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    // ---------------------------------------------------------------
    // Login and registration
    // ---------------------------------------------------------------
    public int registerUser(UserData user, CitizenData citizen) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();

            if (emailExists(con, user.getEmail())) {
                return -1;
            }

            con.setAutoCommit(false);

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, 'CITIZEN')",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordHelper.hashPassword(user.getPassword()));
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int userId = keys.getInt(1);
            keys.close();
            ps.close();

            PreparedStatement ps2 = con.prepareStatement(
                "INSERT INTO citizens (user_id, phone, address) VALUES (?, ?, ?)");
            ps2.setInt(1, userId);
            ps2.setString(2, citizen.getPhone());
            ps2.setString(3, citizen.getAddress());
            ps2.executeUpdate();
            ps2.close();

            con.commit();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    public UserData loginUser(UserData user) {
        UserData found = null;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT user_id, full_name, email, role FROM users "
                + "WHERE email = ? AND password_hash = ? AND role = ?");
            ps.setString(1, user.getEmail());
            ps.setString(2, PasswordHelper.hashPassword(user.getPassword()));
            ps.setString(3, user.getRole());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                found = new UserData();
                found.setUserId(rs.getInt("user_id"));
                found.setFullName(rs.getString("full_name"));
                found.setEmail(rs.getString("email"));
                found.setRole(rs.getString("role"));
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return found;
    }

    public int getCitizenIdByUserId(int userId) {
        int citizenId = 0;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement("SELECT citizen_id FROM citizens WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                citizenId = rs.getInt("citizen_id");
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return citizenId;
    }

    public StaffData getStaffByUserId(int userId) {
        StaffData staff = null;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT s.staff_id, s.user_id, s.department_id, s.phone, s.designation, "
                + "u.full_name, u.email, d.department_name "
                + "FROM staff s "
                + "JOIN users u ON s.user_id = u.user_id "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "WHERE s.user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                staff = new StaffData();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setUserId(rs.getInt("user_id"));
                staff.setDepartmentId(rs.getInt("department_id"));
                staff.setPhone(rs.getString("phone"));
                staff.setDesignation(rs.getString("designation"));
                staff.setFullName(rs.getString("full_name"));
                staff.setEmail(rs.getString("email"));
                staff.setDepartmentName(rs.getString("department_name"));
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return staff;
    }

    // ---------------------------------------------------------------
    // Locations and departments
    // ---------------------------------------------------------------
    public ArrayList<LocationData> getAllLocations() {
        ArrayList<LocationData> list = new ArrayList<LocationData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT location_id, area_name, city, state, pincode FROM locations ORDER BY area_name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocationData location = new LocationData();
                location.setLocationId(rs.getInt("location_id"));
                location.setAreaName(rs.getString("area_name"));
                location.setCity(rs.getString("city"));
                location.setState(rs.getString("state"));
                location.setPincode(rs.getString("pincode"));
                list.add(location);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public ArrayList<DepartmentData> getAllDepartments() {
        ArrayList<DepartmentData> list = new ArrayList<DepartmentData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT department_id, department_name, description FROM departments ORDER BY department_name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DepartmentData department = new DepartmentData();
                department.setDepartmentId(rs.getInt("department_id"));
                department.setDepartmentName(rs.getString("department_name"));
                department.setDescription(rs.getString("description"));
                list.add(department);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public int addDepartment(DepartmentData department) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();

            PreparedStatement check = con.prepareStatement("SELECT department_id FROM departments WHERE department_name = ?");
            check.setString(1, department.getDepartmentName());
            ResultSet rs = check.executeQuery();
            boolean exists = rs.next();
            rs.close();
            check.close();

            if (exists) {
                return -1;
            }

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO departments (department_name, description) VALUES (?, ?)");
            ps.setString(1, department.getDepartmentName());
            ps.setString(2, department.getDescription());
            ps.executeUpdate();
            ps.close();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    // ---------------------------------------------------------------
    // Complaints
    // ---------------------------------------------------------------
    public int submitComplaint(ComplaintData complaint, String email) {
        int complaintId = 0;
        Connection con = null;

        try {
            con = getConn();

            // find the citizen who is logged in
            PreparedStatement find = con.prepareStatement(
                "SELECT ci.citizen_id, u.user_id FROM citizens ci "
                + "JOIN users u ON ci.user_id = u.user_id WHERE u.email = ?");
            find.setString(1, email);
            ResultSet rs = find.executeQuery();
            if (!rs.next()) {
                rs.close();
                find.close();
                return 0;
            }
            int citizenId = rs.getInt("citizen_id");
            int userId = rs.getInt("user_id");
            rs.close();
            find.close();

            con.setAutoCommit(false);

            // 1. save the complaint
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO complaints (citizen_id, category, description, location_id, landmark, priority, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')",
                Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, citizenId);
            ps.setString(2, complaint.getCategory());
            ps.setString(3, complaint.getDescription());
            ps.setInt(4, complaint.getLocationId());
            ps.setString(5, complaint.getLandmark());
            ps.setString(6, complaint.getPriority());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int newId = keys.getInt(1);
            keys.close();
            ps.close();

            // 2. generate the unique code: SCC + (1000 + id)  ->  SCC1001, SCC1002 ...
            String code = "SCC" + (1000 + newId);
            PreparedStatement ps2 = con.prepareStatement("UPDATE complaints SET complaint_code = ? WHERE complaint_id = ?");
            ps2.setString(1, code);
            ps2.setInt(2, newId);
            ps2.executeUpdate();
            ps2.close();

            // 3. first history record
            insertHistory(con, newId, "PENDING", "Complaint submitted by citizen.", userId);

            con.commit();

            complaint.setComplaintId(newId);
            complaint.setComplaintCode(code);
            complaintId = newId;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            complaintId = 0;
        } finally {
            closeConnection(con);
        }

        return complaintId;
    }

    public ComplaintData trackComplaint(String complaintCode) {
        ArrayList<ComplaintData> list = readComplaintList("WHERE c.complaint_code = ?", 0, complaintCode, false, true);
        if (list.size() == 0) {
            return null;
        }
        return list.get(0);
    }

    public ArrayList<HistoryData> getComplaintHistory(int complaintId) {
        ArrayList<HistoryData> list = new ArrayList<HistoryData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT h.history_id, h.complaint_id, h.status, h.remarks, h.updated_by, h.updated_at, "
                + "u.full_name, u.role "
                + "FROM complaint_history h JOIN users u ON h.updated_by = u.user_id "
                + "WHERE h.complaint_id = ? ORDER BY h.updated_at DESC, h.history_id DESC");
            ps.setInt(1, complaintId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                HistoryData history = new HistoryData();
                history.setHistoryId(rs.getInt("history_id"));
                history.setComplaintId(rs.getInt("complaint_id"));
                history.setStatus(rs.getString("status"));
                history.setRemarks(rs.getString("remarks"));
                history.setUpdatedBy(rs.getInt("updated_by"));
                history.setUpdatedByName(rs.getString("full_name"));
                history.setRole(rs.getString("role"));
                history.setUpdatedAt(rs.getString("updated_at"));
                list.add(history);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public ArrayList<ImageData> getComplaintImages(int complaintId) {
        ArrayList<ImageData> list = new ArrayList<ImageData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT image_id, complaint_id, image_path, image_type, uploaded_by, uploaded_at "
                + "FROM complaint_images WHERE complaint_id = ? ORDER BY image_id");
            ps.setInt(1, complaintId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ImageData image = new ImageData();
                image.setImageId(rs.getInt("image_id"));
                image.setComplaintId(rs.getInt("complaint_id"));
                image.setImagePath(rs.getString("image_path"));
                image.setImageType(rs.getString("image_type"));
                image.setUploadedBy(rs.getInt("uploaded_by"));
                image.setUploadedAt(rs.getString("uploaded_at"));
                list.add(image);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public int saveImage(ImageData image) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO complaint_images (complaint_id, image_path, image_type, uploaded_by) VALUES (?, ?, ?, ?)");
            ps.setInt(1, image.getComplaintId());
            ps.setString(2, image.getImagePath());
            ps.setString(3, image.getImageType());
            ps.setInt(4, image.getUploadedBy());
            ps.executeUpdate();
            ps.close();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    public boolean imageRecordExists(String fileName) {
        boolean found = false;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement("SELECT image_id FROM complaint_images WHERE image_path = ?");
            ps.setString(1, fileName);
            ResultSet rs = ps.executeQuery();
            found = rs.next();
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return found;
    }

    public ArrayList<ComplaintData> getComplaintsByCitizen(int citizenId) {
        return readComplaintList("WHERE c.citizen_id = ? ORDER BY c.submitted_at DESC, c.complaint_id DESC",
            citizenId, null, true, false);
    }

    public ArrayList<ComplaintData> getAllComplaints(String status) {
        if (status == null || status.equals("ALL")) {
            return readComplaintList("ORDER BY c.submitted_at DESC, c.complaint_id DESC", 0, null, false, false);
        }
        return readComplaintList("WHERE c.status = ? ORDER BY c.submitted_at DESC, c.complaint_id DESC",
            0, status, false, true);
    }

    // d.department_id is the department of the LATEST assignment, so old assignments are ignored
    public ArrayList<ComplaintData> getComplaintsByDepartment(int departmentId) {
        return readComplaintList("WHERE d.department_id = ? ORDER BY c.submitted_at DESC, c.complaint_id DESC",
            departmentId, null, true, false);
    }

    public int countComplaints(String status) {
        int total = 0;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = null;
            if (status == null || status.equals("ALL")) {
                ps = con.prepareStatement("SELECT COUNT(*) FROM complaints");
            } else {
                ps = con.prepareStatement("SELECT COUNT(*) FROM complaints WHERE status = ?");
                ps.setString(1, status);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return total;
    }

    // ---------------------------------------------------------------
    // Admin actions
    // ---------------------------------------------------------------
    public int assignComplaint(String complaintCode, int departmentId, int adminUserId, String remarks) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();

            // 1. find the complaint
            PreparedStatement ps = con.prepareStatement(
                "SELECT complaint_id, status FROM complaints WHERE complaint_code = ?");
            ps.setString(1, complaintCode);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                rs.close();
                ps.close();
                return -1;
            }
            int complaintId = rs.getInt("complaint_id");
            String status = rs.getString("status");
            rs.close();
            ps.close();

            if (status.equals("RESOLVED") || status.equals("REJECTED")) {
                return -2;
            }

            // 2. find the department
            PreparedStatement ps2 = con.prepareStatement(
                "SELECT department_name FROM departments WHERE department_id = ?");
            ps2.setInt(1, departmentId);
            ResultSet rs2 = ps2.executeQuery();
            if (!rs2.next()) {
                rs2.close();
                ps2.close();
                return -4;
            }
            String departmentName = rs2.getString("department_name");
            rs2.close();
            ps2.close();

            // 3. is it already with this department?
            PreparedStatement ps3 = con.prepareStatement(
                "SELECT department_id FROM assignments WHERE complaint_id = ? "
                + "ORDER BY assigned_at DESC, assignment_id DESC LIMIT 1");
            ps3.setInt(1, complaintId);
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) {
                int currentDepartment = rs3.getInt("department_id");
                if (currentDepartment == departmentId
                        && (status.equals("ASSIGNED") || status.equals("IN_PROGRESS"))) {
                    rs3.close();
                    ps3.close();
                    return -3;
                }
            }
            rs3.close();
            ps3.close();

            // 4. save assignment + change status + write history (all or nothing)
            con.setAutoCommit(false);

            PreparedStatement ps4 = con.prepareStatement(
                "INSERT INTO assignments (complaint_id, department_id, assigned_by, remarks) VALUES (?, ?, ?, ?)");
            ps4.setInt(1, complaintId);
            ps4.setInt(2, departmentId);
            ps4.setInt(3, adminUserId);
            ps4.setString(4, remarks);
            ps4.executeUpdate();
            ps4.close();

            PreparedStatement ps5 = con.prepareStatement(
                "UPDATE complaints SET status = 'ASSIGNED' WHERE complaint_id = ?");
            ps5.setInt(1, complaintId);
            ps5.executeUpdate();
            ps5.close();

            String historyText = "Assigned to " + departmentName + ".";
            if (remarks != null && remarks.length() > 0) {
                historyText = historyText + " " + remarks;
            }
            insertHistory(con, complaintId, "ASSIGNED", historyText, adminUserId);

            con.commit();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    public int updateComplaintStatus(String complaintCode, String status, String remarks, int userId) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();

            PreparedStatement ps = con.prepareStatement("SELECT complaint_id FROM complaints WHERE complaint_code = ?");
            ps.setString(1, complaintCode);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                rs.close();
                ps.close();
                return -1;
            }
            int complaintId = rs.getInt("complaint_id");
            rs.close();
            ps.close();

            con.setAutoCommit(false);

            PreparedStatement ps2 = con.prepareStatement("UPDATE complaints SET status = ? WHERE complaint_id = ?");
            ps2.setString(1, status);
            ps2.setInt(2, complaintId);
            ps2.executeUpdate();
            ps2.close();

            insertHistory(con, complaintId, status, remarks, userId);

            con.commit();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    // ---------------------------------------------------------------
    // Staff action
    // ---------------------------------------------------------------
    public int staffUpdateWork(String complaintCode, String status, String remarks,
            int staffUserId, int departmentId, String imagePath) {
        int result = 0;
        Connection con = null;

        try {
            // the complaint must exist and its LATEST assignment must be this staff member's department
            ComplaintData complaint = trackComplaint(complaintCode);
            if (complaint == null) {
                return -1;
            }
            if (complaint.getDepartmentId() != departmentId) {
                return -2;
            }
            if (complaint.getStatus().equals("RESOLVED") || complaint.getStatus().equals("REJECTED")) {
                return -3;
            }

            con = getConn();
            con.setAutoCommit(false);

            PreparedStatement ps = con.prepareStatement("UPDATE complaints SET status = ? WHERE complaint_id = ?");
            ps.setString(1, status);
            ps.setInt(2, complaint.getComplaintId());
            ps.executeUpdate();
            ps.close();

            insertHistory(con, complaint.getComplaintId(), status, remarks, staffUserId);

            if (imagePath != null) {
                PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO complaint_images (complaint_id, image_path, image_type, uploaded_by) "
                    + "VALUES (?, ?, 'WORK_UPDATE', ?)");
                ps2.setInt(1, complaint.getComplaintId());
                ps2.setString(2, imagePath);
                ps2.setInt(3, staffUserId);
                ps2.executeUpdate();
                ps2.close();
            }

            con.commit();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    // ---------------------------------------------------------------
    // Feedback
    // ---------------------------------------------------------------
    public int submitFeedback(FeedbackData feedback) {
        int result = 0;
        Connection con = null;

        try {
            ComplaintData complaint = trackComplaint(feedback.getComplaintCode());

            if (complaint == null || complaint.getCitizenId() != feedback.getCitizenId()) {
                return -1;
            }
            if (!complaint.getStatus().equals("RESOLVED")) {
                return -2;
            }
            if (complaint.isFeedbackGiven()) {
                return -3;
            }

            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO feedback (complaint_id, citizen_id, rating, comments) VALUES (?, ?, ?, ?)");
            ps.setInt(1, complaint.getComplaintId());
            ps.setInt(2, feedback.getCitizenId());
            ps.setInt(3, feedback.getRating());
            ps.setString(4, feedback.getComments());
            ps.executeUpdate();
            ps.close();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    public ArrayList<FeedbackData> getAllFeedback() {
        ArrayList<FeedbackData> list = new ArrayList<FeedbackData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT f.feedback_id, f.complaint_id, c.complaint_code, f.citizen_id, u.full_name, "
                + "f.rating, f.comments, f.submitted_at "
                + "FROM feedback f "
                + "JOIN complaints c ON f.complaint_id = c.complaint_id "
                + "JOIN citizens ci ON f.citizen_id = ci.citizen_id "
                + "JOIN users u ON ci.user_id = u.user_id "
                + "ORDER BY f.submitted_at DESC, f.feedback_id DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                FeedbackData feedback = new FeedbackData();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setComplaintId(rs.getInt("complaint_id"));
                feedback.setComplaintCode(rs.getString("complaint_code"));
                feedback.setCitizenId(rs.getInt("citizen_id"));
                feedback.setCitizenName(rs.getString("full_name"));
                feedback.setRating(rs.getInt("rating"));
                feedback.setComments(rs.getString("comments"));
                feedback.setSubmittedAt(rs.getString("submitted_at"));
                list.add(feedback);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    // ---------------------------------------------------------------
    // Admin lists
    // ---------------------------------------------------------------
    public ArrayList<CitizenData> getAllCitizens() {
        ArrayList<CitizenData> list = new ArrayList<CitizenData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT ci.citizen_id, ci.user_id, u.full_name, u.email, ci.phone, ci.address "
                + "FROM citizens ci JOIN users u ON ci.user_id = u.user_id ORDER BY ci.citizen_id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CitizenData citizen = new CitizenData();
                citizen.setCitizenId(rs.getInt("citizen_id"));
                citizen.setUserId(rs.getInt("user_id"));
                citizen.setFullName(rs.getString("full_name"));
                citizen.setEmail(rs.getString("email"));
                citizen.setPhone(rs.getString("phone"));
                citizen.setAddress(rs.getString("address"));
                list.add(citizen);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public ArrayList<StaffData> getAllStaff() {
        ArrayList<StaffData> list = new ArrayList<StaffData>();
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(
                "SELECT s.staff_id, s.user_id, s.department_id, s.phone, s.designation, "
                + "u.full_name, u.email, d.department_name "
                + "FROM staff s "
                + "JOIN users u ON s.user_id = u.user_id "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "ORDER BY u.full_name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                StaffData staff = new StaffData();
                staff.setStaffId(rs.getInt("staff_id"));
                staff.setUserId(rs.getInt("user_id"));
                staff.setDepartmentId(rs.getInt("department_id"));
                staff.setPhone(rs.getString("phone"));
                staff.setDesignation(rs.getString("designation"));
                staff.setFullName(rs.getString("full_name"));
                staff.setEmail(rs.getString("email"));
                staff.setDepartmentName(rs.getString("department_name"));
                list.add(staff);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return list;
    }

    public int addStaff(UserData user, StaffData staff) {
        int result = 0;
        Connection con = null;

        try {
            con = getConn();

            if (emailExists(con, user.getEmail())) {
                return -1;
            }

            con.setAutoCommit(false);

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, 'STAFF')",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordHelper.hashPassword(user.getPassword()));
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int userId = keys.getInt(1);
            keys.close();
            ps.close();

            PreparedStatement ps2 = con.prepareStatement(
                "INSERT INTO staff (user_id, department_id, phone, designation) VALUES (?, ?, ?, ?)");
            ps2.setInt(1, userId);
            ps2.setInt(2, staff.getDepartmentId());
            ps2.setString(3, staff.getPhone());
            ps2.setString(4, staff.getDesignation());
            ps2.executeUpdate();
            ps2.close();

            con.commit();
            result = 1;

        } catch (Exception e) {
            e.printStackTrace();
            rollbackConnection(con);
            result = 0;
        } finally {
            closeConnection(con);
        }

        return result;
    }

    private int countRows(String sql) {
        int total = 0;
        Connection con = null;

        try {
            con = getConn();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection(con);
        }

        return total;
    }

    public int countCitizens() {
        return countRows("SELECT COUNT(*) FROM citizens");
    }

    public int countStaff() {
        return countRows("SELECT COUNT(*) FROM staff");
    }

    public int countDepartments() {
        return countRows("SELECT COUNT(*) FROM departments");
    }
}
