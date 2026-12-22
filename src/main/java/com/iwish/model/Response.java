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
public class Response {

    private boolean success;
    private String message;
    private JsonObject data;

    public Response(boolean success, String message, JsonObject data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public JsonObject getData() {
        return data;
    }
}
