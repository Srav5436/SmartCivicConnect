package data;

public class ImageData {

    private int imageId;
    private int complaintId;
    private String imagePath;
    private String imageType;
    private int uploadedBy;
    private String uploadedAt;

    public ImageData() {
    }

    public ImageData(int imageId, int complaintId, String imagePath, String imageType, int uploadedBy, String uploadedAt) {
        this.imageId = imageId;
        this.complaintId = complaintId;
        this.imagePath = imagePath;
        this.imageType = imageType;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public int getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(int uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public String getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(String uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
