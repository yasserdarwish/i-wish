/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.iwish.model.Request;
import java.io.IOException;
import java.net.Socket;
import java.util.function.Consumer;
import com.iwish.models.ChatMessage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import com.google.gson.JsonObject;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
/**
 *
 * @author Lenovo
 */
public class ChatClient extends Thread {

    Socket mySocket;
  private BufferedReader input;
private PrintWriter output;
    String username;
    //volatile so it has the same values across threads.if the user isn't connected ,don't bother showing the message at his screen
    private volatile boolean connected = false;
    //Consumer stores a behavior to execute when given  values
    //final prevents reassignment of the callback, not its repeated execution.
    private final Consumer<ChatMessage> onMessage;

@Override
public void run() {
    try {
        mySocket = new Socket("127.0.0.1", 5005);

        input = new BufferedReader(
                new InputStreamReader(mySocket.getInputStream())
        );

        output = new PrintWriter(mySocket.getOutputStream(), true);

        connected = true;

        String json;

        while ((json = input.readLine()) != null) {

            Response response = JsonUtil.fromJson(json, Response.class);

            JsonObject data = response.getData();

            if (data == null || !data.has("event")) {
                System.out.println(response.getMessage());
                continue;
            }

            String event = data.get("event").getAsString();

            String type;
            String conversationId;

            if (event.equals("PRIVATE_MESSAGE_RECEIVED")) {

                type = "DIRECT";
                conversationId = data.get("sender").getAsString();

            } else if (event.equals("GROUP_MESSAGE_RECEIVED")) {

                type = "GROUP";
                conversationId = data.get("groupId").getAsString();

            } else {
                continue;
            }

            String sender = data.get("sender").getAsString();
            String message = data.get("message").getAsString();

            ChatMessage chatMessage = new ChatMessage(
                    type, conversationId, sender, message
            );

            onMessage.accept(chatMessage);
        }

    } catch (IOException ex) {
        ex.printStackTrace();

    } finally {
        connected = false;

        try {
            if (mySocket != null) {
                mySocket.close();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
    public synchronized void sendMessage(
        String type, String destination, String message) throws IOException {

    if (!connected) {
        throw new IOException("Client is not connected");
    }

    JsonObject data = new JsonObject();
    data.addProperty("message", message);

    RequestType requestType;

    if (type.equals("DIRECT")) {

        requestType = RequestType.SEND_PRIVATE_MESSAGE;
        data.addProperty("destination", destination);

    } else if (type.equals("GROUP")) {

        requestType = RequestType.SEND_GROUP_MESSAGE;
        data.addProperty("groupId", destination);

    } else {
        throw new IOException("Invalid chat type");
    }

    Request request = new Request(requestType, data);

    String json = JsonUtil.toJson(request);

    output.println(json);

    if (output.checkError()) {
        throw new IOException("Failed to send message");
    }
}
    public ChatClient(String username,
            Consumer<ChatMessage> onMessage) {

        this.username = username;
        this.onMessage = onMessage;
    }

    public static void main(String[] args) {

    }

}
