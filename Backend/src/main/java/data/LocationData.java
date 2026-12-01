package data;

public class LocationData {

    private int locationId;
    private String areaName;
    private String city;
    private String state;
    private String pincode;

    public LocationData() {
    }

    public LocationData(int locationId, String areaName, String city, String state, String pincode) {
        this.locationId = locationId;
        this.areaName = areaName;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }
}
