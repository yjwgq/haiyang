package com.ocean.model;

import java.util.Date;

/**
 * 系统操作日志实体
 */
public class SysLog {
    private Long id;
    private Date addtime;
    private String username;      // 操作用户
    private String operation;     // 操作描述
    private String method;        // 请求方法
    private String params;        // 请求参数
    private Long time;           // 执行时长(毫秒)
    private String ip;           // IP地址

    public SysLog() {
    }

    public SysLog(String username, String operation, String method, String params, Long time, String ip) {
        this.username = username;
        this.operation = operation;
        this.method = method;
        this.params = params;
        this.time = time;
        this.ip = ip;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getAddtime() {
        return addtime;
    }

    public void setAddtime(Date addtime) {
        this.addtime = addtime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public Long getTime() {
        return time;
    }

    public void setTime(Long time) {
        this.time = time;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}

