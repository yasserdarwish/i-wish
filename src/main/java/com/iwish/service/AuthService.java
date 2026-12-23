/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.iwish.App;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import com.iwish.util.JsonUtil;
import java.io.IOException;

/**
 *
 * @author Yasser
 */
public class AuthService {
    
    private final NetworkManager networkManager = App.getNetworkManager();
 
    public Response register(String username, String email, String password) throws IOException{
        
        User user = new User(username, email, password, "user");
        JsonObject data = new JsonObject();
        data = JsonUtil.toJsonTree(user).getAsJsonObject();
        
        Request request = new Request(RequestType.REGISTER, data);
        
        return networkManager.sendRequest(request);
    }
}
