package com.iwish.model;

public class Notification {

    private int ntfID;
    private String userName;
    private String Text;
    private String Type;
    private int isRead;
    private String videoPath;

    /** Which wish this notification is about. 0 when it is not about one. */
    private int wishId;

    private String itemName;

    public Notification() {
    }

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

    public void setWishId(int wishId) {
        this.wishId = wishId;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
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

    public int getWishId() {
        return wishId;
    }

    public String getItemName() {
        return itemName;
    }
}
