/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.function.Consumer;
import com.iwish.models.ChatMessage;
//import jakarta.json.Json;
//import jakarta.json.JsonObject;

/**
 *
 * @author Lenovo
 */
public class ChatClient extends Thread {

    Socket mySocket;
    DataInputStream dis;
    DataOutputStream dos;
    String username;
    //volatile so it has the same values across threads.if the user isn't connected ,don't bother showing the message at his screen
    private volatile boolean connected = false;
    //Consumer stores a behavior to execute when given  values
    //final prevents reassignment of the callback, not its repeated execution.
    private final Consumer<ChatMessage> onMessage;

    public void run() {
        try {
            mySocket = new Socket("127.0.0.1", 5005);
            //wrap stream into string 
            dis = new DataInputStream(mySocket.getInputStream());
            dos = new DataOutputStream(mySocket.getOutputStream());
            dos.writeUTF(username);
            //in case i used buffersteram
            dos.flush();

            String replyMsg = dis.readUTF();
            System.out.println(replyMsg);
            //ignore the test 
            if (!replyMsg.equals("Connection successful")) {
                //go to finally and terminate the thread 
                return;
            }

            connected = true;

            while (true) {
                String type = dis.readUTF();
                String conversationId = dis.readUTF();
                String sender = dis.readUTF();
                String message = dis.readUTF();

                ChatMessage chatMessage = new ChatMessage(
                        type, conversationId, sender, message);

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
            throw new IllegalArgumentException("Invalid chat type");
        }

        Request request = new Request(requestType, data);
    }

    public ChatClient(String username,
            Consumer<ChatMessage> onMessage) {

        this.username = username;
        this.onMessage = onMessage;
    }

    public static void main(String[] args) {

    }

}
