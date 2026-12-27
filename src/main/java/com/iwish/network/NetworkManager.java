/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import com.google.gson.JsonObject;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 *
 * @author Yasser
 */
public class NetworkManager {

    private volatile Socket socket;
    BufferedReader reader;
    PrintWriter writer;
    private Thread listenerThread;
    private volatile Consumer<Response> onEvent;
    private volatile Consumer<Response> onChatEvent;
    private volatile CompletableFuture<Response> pendingResponse;
    private static final NetworkManager INSTANCE = new NetworkManager();
    private volatile Runnable onDisconnect;

    private NetworkManager() {
    }

    public static NetworkManager getInstance() {
        return INSTANCE;
    }

    public void setOnDisconnect(Runnable onDisconnect) {
        this.onDisconnect = onDisconnect;
    }

    public synchronized void connect(String host, int port)
            throws IOException {

        if (isConnected()) {
            return;
        }

        if (listenerThread != null && listenerThread.isAlive()) {
            throw new IOException("Previous connection is still closing");
        }

        Socket connection = new Socket(host, port);

        try {

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(
                            connection.getInputStream(),
                            StandardCharsets.UTF_8));

            writer = new PrintWriter(
                    new OutputStreamWriter(
                            connection.getOutputStream(),
                            StandardCharsets.UTF_8), true);

            socket = connection;
            reader = input;

            listenerThread = new Thread(
                    () -> listenForResponses(connection, input));

            listenerThread.setDaemon(true);
            listenerThread.start();

        } catch (IOException | RuntimeException ex) {

            try {
                connection.close();
            } catch (IOException closeEx) {
                ex.addSuppressed(closeEx);
            }

            throw ex;
        }
    }

    public synchronized Response sendRequest(Request request)
            throws IOException {

        if (!isConnected() || listenerThread == null || !listenerThread.isAlive()) {
            throw new IOException("Not connected to server");
        }

        CompletableFuture<Response> future = new CompletableFuture<>();
        pendingResponse = future;

        boolean received = false;

        try {

            if (!isConnected()) {
                throw new IOException("Server disconnected");
            }

            writer.println(JsonUtil.toJson(request));

            if (writer.checkError()) {
                throw new IOException("Failed to send request");
            }

            Response response = future.get(20, TimeUnit.SECONDS);

            received = true;
            return response;

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", ex);

        } catch (ExecutionException ex) {

            throw new IOException("Request failed", ex.getCause());

        } catch (TimeoutException ex) {

            throw new IOException("Server response timed out", ex);

        } finally {

            pendingResponse = null;

            if (!received) {
                try {
                    disconnect();
                } catch (IOException ex) {
                    System.err.println(ex.getMessage());
                }
            }
        }
    }

    public void disconnect() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        socket = null;
        writer = null;
        reader = null;
    }

    public boolean isConnected() {
        return socket != null
                && socket.isConnected()
                && !socket.isClosed()
                && !socket.isOutputShutdown()
                && listenerThread != null
                && listenerThread.isAlive();
    }

    private void listenForResponses(Socket connection,
            BufferedReader input) {

        IOException failure = new IOException("Server disconnected");

        try {
            String json;

            while ((json = input.readLine()) != null) {

                Response response = JsonUtil.fromJson(json, Response.class);

                if (response == null) {
                    throw new IOException("Invalid server response");
                }

                handleResponse(response);
            }

        } catch (IOException | RuntimeException ex) {

            failure = new IOException("Listener stopped", ex);

        } finally {

            try {
                connection.close();
            } catch (IOException ex) {
                failure.addSuppressed(ex);
            }

            CompletableFuture<Response> waiting = pendingResponse;

            if (waiting != null) {
                waiting.completeExceptionally(failure);
            }
            Runnable lost = onDisconnect;
            if (lost != null) {
                lost.run();
            }
        }
    }

    private void handleResponse(Response response) {

        JsonObject data = response.getData();

        if (data != null && data.has("event")) {

            String event = data.get("event").getAsString();

            Consumer<Response> handler;

            if ("PRIVATE_MESSAGE_RECEIVED".equals(event)
                    || "GROUP_MESSAGE_RECEIVED".equals(event)) {

                handler = onChatEvent;

            } else {

                handler = onEvent;
            }

            if (handler != null) {
                handler.accept(response);
            } else {
                System.out.println("Incoming event: " + event);
            }

        } else {

            CompletableFuture<Response> waiting = pendingResponse;

            if (waiting != null) {
                waiting.complete(response);
            }
        }
    }

    public void setOnEvent(Consumer<Response> onEvent) {
        this.onEvent = onEvent;
    }

    public void setOnChatEvent(Consumer<Response> onChatEvent) {
        this.onChatEvent = onChatEvent;
    }
}
