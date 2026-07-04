package com.ocean.model;

import java.util.Date;

public class OceanDevice {
    private Long id;
    private Date addtime;
    private String deviceCode;
    private String deviceName;
    private String deviceLocation;
    private String deviceStatus;
    private String pictures;
    private String model;
    private String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }
    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public String getDeviceLocation() { return deviceLocation; }
    public void setDeviceLocation(String deviceLocation) { this.deviceLocation = deviceLocation; }
    public String getDeviceStatus() { return deviceStatus; }
    public void setDeviceStatus(String deviceStatus) { this.deviceStatus = deviceStatus; }
    public String getPictures() { return pictures; }
    public void setPictures(String pictures) { this.pictures = pictures; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}


