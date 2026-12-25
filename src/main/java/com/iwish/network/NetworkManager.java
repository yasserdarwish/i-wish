/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.google.gson.Gson;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author Yasser
 */
public class NetworkManager {

    Socket socket;
    BufferedReader reader;
    PrintWriter writer;
    private static final NetworkManager INSTANCE = new NetworkManager();
    public static NetworkManager getInstance() { return INSTANCE; }
    
    private NetworkManager(){};
    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);

        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }
    
    public synchronized Response sendRequest(Request request) throws IOException{
        
        if (socket == null || socket.isClosed()) {
            throw new IOException("Not connected to server.");
        }
               
        writer.println(JsonUtil.toJson(request));
        
        if (writer.checkError()) {
            throw new IOException("Failed to send request.");
        }
        
        String response = reader.readLine();
        
        if (response == null){
            throw new IOException("Server Disconnected");
        }
        
        return JsonUtil.fromJson(response, Response.class);
    }
    
    public void disconnect() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
    
    public boolean isConnected() {
        return socket != null
                && socket.isConnected()
                && !socket.isClosed();
    }
}
