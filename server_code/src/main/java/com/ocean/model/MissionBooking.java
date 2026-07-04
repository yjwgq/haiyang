package com.ocean.model;

import java.util.Date;

public class MissionBooking {
    private Long id;
    private Date addtime;
    private String deviceCode;
    private String timeWindow;
    private Date startTime;
    private Date endTime;
    private String username;
    private String realname;
    private String status; // 待审核/通过/拒绝/已取消
    private String reply;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }
    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }
    public String getTimeWindow() { return timeWindow; }
    public void setTimeWindow(String timeWindow) { this.timeWindow = timeWindow; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealname() { return realname; }
    public void setRealname(String realname) { this.realname = realname; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
}

