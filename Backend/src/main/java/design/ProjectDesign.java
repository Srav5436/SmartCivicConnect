package design;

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

public interface ProjectDesign {

    // ---------- Register and login ----------
    // returns 1 = saved, -1 = email already registered, 0 = error
    public int registerUser(UserData user, CitizenData citizen);

    // returns the user when email, password and role match, otherwise null
    public UserData loginUser(UserData user);

    // returns the citizen id, or 0 when this user is not a citizen
    public int getCitizenIdByUserId(int userId);

    public StaffData getStaffByUserId(int userId);

    // ---------- Locations and departments ----------
    public ArrayList<LocationData> getAllLocations();

    public ArrayList<DepartmentData> getAllDepartments();

    // returns 1 = saved, -1 = department name already exists, 0 = error
    public int addDepartment(DepartmentData department);

    // ---------- Complaints ----------
    // returns the new complaint id (greater than 0) or 0 on error.
    // the complaint code (SCC1001...) is set inside the ComplaintData object
    public int submitComplaint(ComplaintData complaint, String email);

    public ComplaintData trackComplaint(String complaintCode);

    public ArrayList<HistoryData> getComplaintHistory(int complaintId);

    public ArrayList<ImageData> getComplaintImages(int complaintId);

    public int saveImage(ImageData image);

    public boolean imageRecordExists(String fileName);

    public ArrayList<ComplaintData> getComplaintsByCitizen(int citizenId);

    // status can be ALL, PENDING, ASSIGNED, IN_PROGRESS, RESOLVED or REJECTED
    public ArrayList<ComplaintData> getAllComplaints(String status);

    // only complaints whose LATEST assignment belongs to this department
    public ArrayList<ComplaintData> getComplaintsByDepartment(int departmentId);

    public int countComplaints(String status);

    // ---------- Admin actions ----------
    // returns 1 = assigned, -1 = complaint not found, -2 = complaint already closed,
    // -3 = already with this department, -4 = department not found, 0 = error
    public int assignComplaint(String complaintCode, int departmentId, int adminUserId, String remarks);

    // returns 1 = updated, -1 = complaint not found, 0 = error
    public int updateComplaintStatus(String complaintCode, String status, String remarks, int userId);

    // ---------- Staff action ----------
    // returns 1 = saved, -1 = complaint not found, -2 = belongs to another department,
    // -3 = complaint already closed, 0 = error
    public int staffUpdateWork(String complaintCode, String status, String remarks,
            int staffUserId, int departmentId, String imagePath);

    // ---------- Feedback ----------
    // returns 1 = saved, -1 = not your complaint, -2 = not resolved yet, -3 = already given, 0 = error
    public int submitFeedback(FeedbackData feedback);

    public ArrayList<FeedbackData> getAllFeedback();

    // ---------- Admin lists and counts ----------
    public ArrayList<CitizenData> getAllCitizens();

    public ArrayList<StaffData> getAllStaff();

    // returns 1 = saved, -1 = email already exists, 0 = error
    public int addStaff(UserData user, StaffData staff);

    public int countCitizens();

    public int countStaff();

    public int countDepartments();
}
