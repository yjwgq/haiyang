package com.ocean.model;

import java.util.Date;

public class Storeup {
    private Long id;
    private Date addtime;
    private Long userid;
    private Long refid;
    private String tablename;
    private String name;
    private String picture;
    private String inteltype;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }

    public Long getUserid() { return userid; }
    public void setUserid(Long userid) { this.userid = userid; }

    public Long getRefid() { return refid; }
    public void setRefid(Long refid) { this.refid = refid; }

    public String getTablename() { return tablename; }
    public void setTablename(String tablename) { this.tablename = tablename; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }

    public String getInteltype() { return inteltype; }
    public void setInteltype(String inteltype) { this.inteltype = inteltype; }
}

