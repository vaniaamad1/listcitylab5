package com.example.listycitylab3;

public class City {

    private String cityName;
    private String province;

    public City() {}

    public City(String cityName, String province) {
        this.cityName = cityName;
        this.province = province;
    }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    @Override
    public String toString() {
        return cityName + ", " + province;
    }
}