package com.iwish;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import com.google.gson.JsonObject;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
import com.iwish.model.Request;
import com.iwish.network.RequestType;

public class JsonTestServer {

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(5005)) {

            System.out.println("Test server waiting...");

            try (Socket socket = server.accept()) {

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter output = new PrintWriter(
                        socket.getOutputStream(), true);

                String json;

                while ((json = input.readLine()) != null) {

                    System.out.println("Received: " + json);

                    Request request = JsonUtil.fromJson(json, Request.class);

                    JsonObject data = new JsonObject();

                    if (request.getType() == RequestType.SEND_PRIVATE_MESSAGE) {

                        data.addProperty("event", "PRIVATE_MESSAGE_RECEIVED");

                        data.addProperty("sender",
                                request.getData().get("destination").getAsString());

                    } else if (request.getType() == RequestType.SEND_GROUP_MESSAGE) {

                        data.addProperty("event", "GROUP_MESSAGE_RECEIVED");

                        data.addProperty("groupId",
                                request.getData().get("groupId").getAsString());

                        data.addProperty("sender", "omar");

                    } else {
                        continue;
                    }

                    data.addProperty("message", "Hello! I received your message.");

                    Response response
                            = new Response(true, "Incoming message", data);

                    output.println(JsonUtil.toJson(response));
                }
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
