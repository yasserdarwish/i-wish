/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

/**
 *
 * @author youss
 */
public class Wish {
    
    private int id;
    private String username;
    private int itemId;
    private double collectedAmount;
    private String status;

    public Wish() {
    }
    
    public Wish(int id, String username, int itemId, double collectedAmount, String status) {
        this.id = id;
    this.username = username;
       this.itemId = itemId;
      this.collectedAmount = collectedAmount;
       this.status = status;
    }
    public void setId(int id) {
    this.id = id;
    }  
    public int getId() {
    return id;
    }   
    public void setUsername(String username) {
    this.username = username;
    }   
    public String getUsername() {
    return username;
    }
    public void setItemId(int itemId) {
    this.itemId = itemId;
    }
    public int getItemId() {
    return itemId;
    }
    public void setCollectedAmount(double collectedAmount) {
    this.collectedAmount = collectedAmount;
    }   
    public double getCollectedAmount() {
    return collectedAmount;
    }
    public void setStatus(String status) {
    this.status = status;
    }
    public String getStatus() {
    return status;
    }
}
