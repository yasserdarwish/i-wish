package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import java.io.IOException;
import com.iwish.models.ChatMessage;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class ChatService {
    //Temporary collection for received messages, including messages whose conversations aren't currently open.

    private static final List<ChatMessage> messages
            = Collections.synchronizedList(new ArrayList<>());

    public static Response sendMessage(
            String type,
            String destination,
            String message) throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("message", message);

        RequestType requestType;

        if ("DIRECT".equals(type)) {

            requestType = RequestType.SEND_PRIVATE_MESSAGE;
            data.addProperty("destination", destination);

        } else if ("GROUP".equals(type)) {

            requestType = RequestType.SEND_GROUP_MESSAGE;
            data.addProperty("groupId", destination);

        } else {
            throw new IOException("Invalid chat type");
        }

        Request request = new Request(requestType, data);

        return NetworkManager.getInstance().sendRequest(request);
    }

    public static void handleEvent(Response response) {

        JsonObject data = response.getData();

        if (data == null || !data.has("event")) {
            return;
        }

        String event = data.get("event").getAsString();

        String type;
        String conversationId;

        if ("PRIVATE_MESSAGE_RECEIVED".equals(event)) {

            type = "DIRECT";
            conversationId = data.get("sender").getAsString();

        } else if ("GROUP_MESSAGE_RECEIVED".equals(event)) {

            type = "GROUP";
            conversationId = data.get("groupId").getAsString();

        } else {
            return;
        }

        String sender = data.get("sender").getAsString();
        String message = data.get("message").getAsString();

        ChatMessage chatMessage = new ChatMessage(
                type, conversationId, sender, message
        );

        messages.add(chatMessage);
    }
}
