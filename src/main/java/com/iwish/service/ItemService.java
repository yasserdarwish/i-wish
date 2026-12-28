/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import com.iwish.model.Item;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.RequestType;
import com.iwish.network.NetworkManager;
import com.iwish.util.JsonUtil;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author malak
 */
public class ItemService {

    public static List<Item> getAllItems() throws IOException {
        Request request = new Request(
                RequestType.GET_ALL_ITEMS,
                null
        );

        Response response
                = NetworkManager.getInstance().sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        Type itemListType= new TypeToken<List<Item>>() {}.getType();

        return JsonUtil.fromJson(response.getData().getAsJsonObject().get("items"), itemListType);
    }
}
