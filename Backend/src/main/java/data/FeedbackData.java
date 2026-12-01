package data;

public class FeedbackData {

    private int feedbackId;
    private int complaintId;
    private String complaintCode;
    private int citizenId;
    private String citizenName;
    private int rating;
    private String comments;
    private String submittedAt;

    public FeedbackData() {
    }

    public FeedbackData(int feedbackId, int complaintId, String complaintCode, int citizenId, String citizenName, int rating, String comments, String submittedAt) {
        this.feedbackId = feedbackId;
        this.complaintId = complaintId;
        this.complaintCode = complaintCode;
        this.citizenId = citizenId;
        this.citizenName = citizenName;
        this.rating = rating;
        this.comments = comments;
        this.submittedAt = submittedAt;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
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

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }
}
