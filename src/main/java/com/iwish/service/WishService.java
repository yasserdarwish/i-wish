/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.iwish.model.Item;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import com.iwish.util.JsonUtil;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author youss
 */
public class WishService {
    
    
    public static void addItem(String username, int itemId) throws IOException {
      JsonObject data = new JsonObject();
      data.addProperty("username", username);
    data.addProperty("itemId", itemId);

     Response res = NetworkManager.getInstance()
          .sendRequest(new Request(RequestType.ADD_WISHLIST_ITEM, data));
        if (!res.isSuccess()) {
       throw new IOException(res.getMessage());
        }
    }
    public static void createWishlist(String username, String name) throws IOException {
        JsonObject data = new JsonObject();
      data.addProperty("username", username);
       if (name != null) {
            data.addProperty("name", name);
        }
        Response res = NetworkManager.getInstance()
                .sendRequest(new Request(RequestType.CREATE_WISHLIST, data));
        if (!res.isSuccess()) {
            throw new IOException(res.getMessage());
        }
    }

    public static void removeItem(String username, int itemId) throws IOException {
        JsonObject data = new JsonObject();
     data.addProperty("username", username);
      data.addProperty("itemId", itemId);
        Response res = NetworkManager.getInstance()
     .sendRequest(new Request(RequestType.REMOVE_WISHLIST_ITEM, data));
        if (!res.isSuccess()) {
            throw new IOException(res.getMessage());
        }
    }
    
    
    public static void updateItem(Item item) throws IOException {
    JsonObject data = new JsonObject();
    data.add("item", JsonUtil.toJsonTree(item));

    Response res = NetworkManager.getInstance()
            .sendRequest(new Request(RequestType.UPDATE_ITEM, data));
    if (!res.isSuccess()) {
        throw new IOException(res.getMessage());
    }
}    
    
    
    
 public static List<Integer> getItemIds(String username) throws IOException {
    JsonObject data = new JsonObject();
    data.addProperty("username", username);
    Response res = NetworkManager.getInstance()
            .sendRequest(new Request(RequestType.GET_WISHLIST, data));

    System.out.println("[CLIENT] GET_WISHLIST success=" + res.isSuccess()
            + " msg=" + res.getMessage()
            + " data=" + res.getData());

    if (!res.isSuccess()) {
        throw new IOException(res.getMessage());
    }
    if (res.getData() == null || !res.getData().has("itemIds")
            || !res.getData().get("itemIds").isJsonArray()) {
        return Collections.emptyList();
    }

    Type listType = new TypeToken<List<Integer>>() {}.getType();
    List<Integer> ids = JsonUtil.fromJson(res.getData().get("itemIds"), listType);
    return ids != null ? ids : Collections.emptyList();
}

}
    
    
    
    
    
    
    
    

