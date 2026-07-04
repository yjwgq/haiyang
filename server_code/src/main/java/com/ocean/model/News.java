package com.ocean.model;

import java.util.Date;

public class News {
    private Long id;
    private Date addtime;
    private String title;
    private String introduction;
    private String picture;
    private String content;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }
    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}

