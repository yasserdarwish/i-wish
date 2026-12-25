/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Notification;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import com.iwish.util.JsonUtil;
import com.iwish.util.Session;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author Yasser
 */
public class NotificationService {
    
    private final NetworkManager networkManager = NetworkManager.getInstance();
    
    public Response getNotifications(User user) throws IOException{
        
        if (Session.getUsername() == null){
            return new Response(false, "Please Signin to see your notifications", null);
        }

        JsonObject data = new JsonObject();
        
        data = JsonUtil.toJsonTree(user).getAsJsonObject();
        
        Request request = new Request(RequestType.GET_NOTIFICATIONS, data);
        
        return networkManager.sendRequest(request); 
    }
}
