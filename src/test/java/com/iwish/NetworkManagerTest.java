package com.iwish;



import com.google.gson.JsonObject;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
import com.iwish.network.NetworkManager;
import com.iwish.network.RequestType;
import java.io.*;
import java.net.*;

public class NetworkManagerTest {

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(
                0, 1, InetAddress.getLoopbackAddress())) {

            Thread testServer = new Thread(() -> {

                try (Socket client = server.accept()) {

                    BufferedReader input = new BufferedReader(
                            new InputStreamReader(client.getInputStream()));

                    PrintWriter output = new PrintWriter(
                            client.getOutputStream(), true);

                    System.out.println("Request: " + input.readLine());

                    JsonObject event = new JsonObject();
                    event.addProperty("event", "PRIVATE_MESSAGE_RECEIVED");
                    event.addProperty("sender", "omar");
                    event.addProperty("message", "Hello!");

                    output.println(JsonUtil.toJson(
                            new Response(true, "Incoming message", event)));

                    output.println(JsonUtil.toJson(
                            new Response(true, "Items received", null)));

                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });

            testServer.start();

            NetworkManager manager = NetworkManager.getInstance();

            try {
                manager.connect(server.getInetAddress().getHostAddress(),
                        server.getLocalPort());

                Response response = manager.sendRequest(
                        new Request(RequestType.GET_ALL_ITEMS,
                                new JsonObject()));

                System.out.println("Returned response: "
                        + response.getMessage());

                if (response.isSuccess()
                        && "Items received".equals(response.getMessage())) {
                    System.out.println("TEST PASSED");
                } else {
                    throw new AssertionError("Incorrect response returned");
                }

            } finally {
                manager.disconnect();
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}