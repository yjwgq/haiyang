package com.ocean.model;

import java.util.Date;

public class MissionRecord {
    private Long id;
    private Date addtime;
    private String deviceCode;
    private String username;
    private Date beginTime;
    private Date finishTime;
    private Integer durationMin;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }
    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Date getBeginTime() { return beginTime; }
    public void setBeginTime(Date beginTime) { this.beginTime = beginTime; }
    public Date getFinishTime() { return finishTime; }
    public void setFinishTime(Date finishTime) { this.finishTime = finishTime; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}

