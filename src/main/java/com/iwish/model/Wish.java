/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

/**
 *
 * @author malak
 */
public class Wish {
     private int id;
    private String username;
    private int itemId;
    private double collectedAmount;
    private String status;        // "open" or "funded"
    private Item item;            // name, price and image come from here

    public Wish(int id, String username, int itemId,
                double collectedAmount, String status, Item item) {
        this.id = id;
        this.username = username;
        this.itemId = itemId;
        this.collectedAmount = collectedAmount;
        this.status = status;
        this.item = item;
    }

    public int getId()                { return id; }
    public String getUsername()       { return username; }
    public int getItemId()            { return itemId; }
    public double getCollectedAmount(){ return collectedAmount; }
    public String getStatus()         { return status; }
    public Item getItem()             { return item; }
}
