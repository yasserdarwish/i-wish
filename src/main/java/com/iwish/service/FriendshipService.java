package com.iwish.service;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.iwish.model.Friendship;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import com.iwish.util.JsonUtil;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class FriendshipService {

    public static Response sendRequest(String requester, String receiver)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("requester", requester);
        data.addProperty("receiver", receiver);

        Request request = new Request(
                RequestType.SEND_FRIEND_REQUEST,
                data
        );

        Response response
                = NetworkManager.getInstance().sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return response;
    }

    public static Response acceptRequest(String requester, String receiver)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("requester", requester);
        data.addProperty("receiver", receiver);

        Request request = new Request(
                RequestType.ACCEPT_FRIEND_REQUEST,
                data
        );
        Response response = NetworkManager.getInstance().sendRequest(request);
        return response;
    }

    public static Response rejectRequest(String requester, String receiver)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("requester", requester);
        data.addProperty("receiver", receiver);

        Request request = new Request(
                RequestType.REJECT_FRIEND_REQUEST,
                data
        );
        Response response = NetworkManager.getInstance().sendRequest(request);
        return response;
    }

    public static Response removeFriend(String requester, String receiver)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("requester", requester);
        data.addProperty("receiver", receiver);

        Request request = new Request(
                RequestType.REMOVE_FRIEND,
                data
        );
        Response response = NetworkManager.getInstance().sendRequest(request);
        return response;
    }

    public static Response getFriends(String username)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("username", username);

        Request request = new Request(
                RequestType.GET_FRIENDS,
                data
        );

        return NetworkManager.getInstance().sendRequest(request);
    }
  public static Response getNotFriends(String username, String searchTerm)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("searchterm", searchTerm);
        Request request = new Request(
                RequestType.SEARCH_USER,
                data
        );

        return NetworkManager.getInstance().sendRequest(request);
    }
    public static List<User> getRequests(String username)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("username", username);

        Request request = new Request(
                RequestType.GET_FRIEND_REQUESTS,
                data
        );
        Response response = NetworkManager.getInstance().sendRequest(request);
        Type userListType = new TypeToken<List<User>>() {
        }.getType();

        return JsonUtil.fromJson(response.getData().getAsJsonObject().get("requests"), userListType);
    }
}
