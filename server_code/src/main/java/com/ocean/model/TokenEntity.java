package com.ocean.model;

import java.util.Date;

public class TokenEntity {
    private Long id;
    private Long userid;
    private String username;
    private String tablename;
    private String role;
    private String token;
    private Date addtime;
    private Date expiratedtime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTablename() { return tablename; }
    public void setTablename(String tablename) { this.tablename = tablename; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }
    public Date getExpiratedtime() { return expiratedtime; }
    public void setExpiratedtime(Date expiratedtime) { this.expiratedtime = expiratedtime; }
}


