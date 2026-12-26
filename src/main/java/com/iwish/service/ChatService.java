package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import java.io.IOException;
import com.iwish.models.ChatMessage;
import java.util.function.Consumer;
import com.iwish.model.User;
import com.iwish.util.JsonUtil;
import com.google.gson.reflect.TypeToken;
import java.util.List;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import com.iwish.models.GiftChat;
import com.google.gson.JsonArray;

public class ChatService {

    public static List<User> getChatFriends(String username)
            throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("username", username);

        Request request = new Request(RequestType.GET_FRIENDS, data);

        Response response = NetworkManager.getInstance()
                .sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return JsonUtil.fromJson(
                response.getData().get("friends"),
                new TypeToken<List<User>>() {
                }.getType()
        );
    }
    private static volatile Consumer<ChatMessage> onMessage;

    public static void setOnMessage(Consumer<ChatMessage> callback) {
        onMessage = callback;
    }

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

        int messageId = data.has("messageId")
                ? data.get("messageId").getAsInt()
                : 0;

        ChatMessage chatMessage = new ChatMessage(
                messageId, type, conversationId, sender, message,
                readSentAt(data)
        );
        Consumer<ChatMessage> callback = onMessage;

        if (callback != null) {
            callback.accept(chatMessage);
        }

    }

    public static List<ChatMessage> getPrivateMessages(
            String destination) throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("destination", destination);

        Request request = new Request(
                RequestType.GET_PRIVATE_MESSAGES, data);

        Response response = NetworkManager.getInstance()
                .sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        List<ChatMessage> messages = new ArrayList<>();

        for (JsonElement element
                : response.getData().getAsJsonArray("messages")) {

            JsonObject item = element.getAsJsonObject();

            messages.add(new ChatMessage(
                    item.get("messageId").getAsInt(),
                    "DIRECT",
                    destination,
                    item.get("sender").getAsString(),
                    item.get("message").getAsString(),
                    readSentAt(item)
            ));
        }

        return messages;
    }

    public static List<GiftChat> getGiftChats() throws IOException {

        Request request = new Request(
                RequestType.GET_GROUPS, new JsonObject());

        Response response
                = NetworkManager.getInstance().sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        List<GiftChat> groups = new ArrayList<>();

        JsonArray array = response.getData().getAsJsonArray("groups");

        for (JsonElement element : array) {

            JsonObject group = element.getAsJsonObject();

            groups.add(new GiftChat(
                    group.get("groupId").getAsString(),
                    group.get("wishId").getAsInt(),
                    group.get("giftName").getAsString(),
                    group.get("recipient").getAsString(),
                    group.get("collectedAmount").getAsDouble(),
                    group.get("price").getAsDouble()
            ));
        }

        return groups;
    }

    public static List<ChatMessage> getGroupMessages(
            String groupId) throws IOException {

        JsonObject data = new JsonObject();
        data.addProperty("groupId", groupId);

        Request request = new Request(
                RequestType.GET_GROUP_MESSAGES, data);

        Response response
                = NetworkManager.getInstance().sendRequest(request);

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        List<ChatMessage> messages = new ArrayList<>();

        JsonArray array
                = response.getData().getAsJsonArray("messages");

        for (JsonElement element : array) {

            JsonObject msg = element.getAsJsonObject();

            messages.add(new ChatMessage(
                    msg.get("messageId").getAsInt(),
                    "GROUP",
                    groupId,
                    msg.get("sender").getAsString(),
                    msg.get("message").getAsString(),
                    readSentAt(msg)
            ));
        }

        return messages;
    }

    public static Long readSentAt(JsonObject data) {

        JsonElement value = data == null
                ? null
                : data.get("sentAt");

        if (value == null || value.isJsonNull()) {
            return null;
        }

        return value.getAsLong();
    }
}
