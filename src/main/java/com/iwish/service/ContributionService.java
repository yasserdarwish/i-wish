package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import java.io.IOException;

/**
 * Client side of chipping in. Sits on a background thread, like the other
 * services, because sendRequest blocks until the server answers.
 *
 * @author Yasser
 */
public class ContributionService {

    public static Response contribute(String username, int wishId, double amount) throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("wishId", wishId);
        data.addProperty("amount", amount);

        Response res = NetworkManager.getInstance()
                .sendRequest(new Request(RequestType.CONTRIBUTE_TO_ITEM, data));

        if (!res.isSuccess()) {
            throw new IOException(res.getMessage());
        }

        return res;
    }
}
