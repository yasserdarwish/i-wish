/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.function.BiConsumer;
/**
 *
 * @author Lenovo
 */
public class ChatClient extends Thread{
    Socket mySocket;
    DataInputStream dis ;
    DataOutputStream dos;
    String username;//unique
    private volatile boolean connected = false;
    private final BiConsumer<String, String> onMessage;
    public void run(){
               try{
        mySocket = new Socket("127.0.0.1", 5005);
        dis = new DataInputStream(mySocket.getInputStream ());
        dos = new DataOutputStream(mySocket.getOutputStream ());
        //dos.writeUTF("Test Test");
      dos.writeUTF(username);
dos.flush();

String replyMsg = dis.readUTF();
System.out.println(replyMsg);

if (!replyMsg.equals("Connection successful")) {
    return;
}

connected = true;

/*while (true) {
    String senderUsername = dis.readUTF();
    String message = dis.readUTF();

    System.out.println(senderUsername + ": " + message);
}*/
while (true) {

    String senderUsername = dis.readUTF();
    String message = dis.readUTF();

    onMessage.accept(senderUsername, message);
}
        }
        catch(IOException ex){
            ex.printStackTrace();
        }
       finally {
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
        String receiverUsername, String message) throws IOException {

    if (!connected) {
        throw new IOException("Client is not connected");
    }

    dos.writeUTF(receiverUsername);
    dos.writeUTF(message);
    dos.flush();
}
   /* public ChatClient(String username){
        this.username=username;
 


    }*/
    public ChatClient(String username,
                  BiConsumer<String, String> onMessage) {

    this.username = username;
    this.onMessage = onMessage;
}

    public static void main(String[] args){
           // ChatClient client = new ChatClient("sama");
            //client.start();
    }

}
