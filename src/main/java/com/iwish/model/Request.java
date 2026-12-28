/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

import com.google.gson.JsonObject;
import com.iwish.network.RequestType;

/**
 *
 * @author Yasser
 */
public class Request {
    private RequestType type;
    private JsonObject data;
    
    public Request(RequestType type, JsonObject data){
        this.type = type;
        this.data = data;
    }
    
    public RequestType getType() {
        return type;
    }

    public JsonObject getData() {
        return data;
    }
    
}
