/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

/**
 *
 * @author Yasser
 */
public class Notification {
    private int ntfID;
    private String userName;
    private String Text;
    private String Type;
    private int isRead;
    private String videoPath;
    
    public Notification(){}

    public Notification(String userName, String Text, String Type, int isRead, String videoPath) {
        this.userName = userName;
        this.Text = Text;
        this.Type = Type;
        this.isRead = isRead;
        this.videoPath = videoPath;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setText(String Text) {
        this.Text = Text;
    }

    public void setType(String Type) {
        this.Type = Type;
    }

    public void setIsRead(int isRead) {
        this.isRead = isRead;
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath;
    }

    public String getUserName() {
        return userName;
    }

    public String getText() {
        return Text;
    }

    public String getType() {
        return Type;
    }

    public int getIsRead() {
        return isRead;
    }

    public String getVideoPath() {
        return videoPath;
    }
}
