/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Lenovo
 */
public class ChatHandler extends Thread {

    private DataInputStream dis;
    private DataOutputStream dos;
    private String username;
    private Socket socket;
    //for now 
    private static final Map<String, ChatHandler> onlineClients = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> groupMembers
            = Map.of("gift101", Set.of("omar", "nour", "sama"));
//for group    
// static Vector<ChatHandler> clientsVector =new Vector<ChatHandler>();

    private void sendMessageToGroup(String groupId, String message) {

        Set<String> members = groupMembers.get(groupId);

        if (members == null || !members.contains(username)) {
            return;
        }

        for (String member : members) {

            if (member.equals(username)) {
                continue;
            }

            ChatHandler receiver = onlineClients.get(member);

            if (receiver != null) {
                try {
                    receiver.sendMessage("GROUP", groupId, username, message);
                } catch (IOException ex) {
                    System.out.println("Delivery failed: " + member);
                }
            }
        }
    }

    public ChatHandler(Socket cs) {
        this.socket = cs;
        /*try {
            dis = new DataInputStream(cs.getInputStream());
            dos = new DataOutputStream(cs.getOutputStream());
           // ChatHandler.clientsVector.add(this);
            //start();
        } catch (IOException ex) {
            System.getLogger(ChatHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);//change for later 
        }*/
    }

    public void run() {
        //  while(true){
        try {
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());
            username = dis.readUTF();
            System.out.println("Attempting to connect: " + username);
System.out.println("Existing users: " + onlineClients.keySet());
            //putIfAbsent() to prevent two connections from registering the same username during our test.
            synchronized (this) {

                if (onlineClients.putIfAbsent(username, this) != null) {
                    dos.writeUTF("User already connected");
                    dos.flush();
                    return;
                }

                System.out.println(username + " connected");
                dos.writeUTF("Connection successful");
                System.out.println(onlineClients.keySet());
                dos.flush();
            }
            while (true) {

                String type = dis.readUTF();
                String destination = dis.readUTF();
                String message = dis.readUTF();

                if (type.equals("DIRECT")) {

                    ChatHandler receiver = onlineClients.get(destination);

                    if (receiver != null) {
                        try {
                           receiver.sendMessage("DIRECT", username, username, message);
                        } catch (IOException ex) {
                            System.out.println("Delivery failed: " + destination);
                        }
                    } else {
                        System.out.println(destination + " is offline");
                    }

                } else if (type.equals("GROUP")) {

                    sendMessageToGroup(destination, message);

                }
            }
            //String str = dis.readUTF();//blocking , we don't want to block the entire server , so we put it in a thread on its own
            //for group 
            // sendMessageToAll(str);
        } catch (IOException ex) {
            ex.printStackTrace();//change for later , all exceptions must be handled better without all the log 
        } finally {
            try {
                //removes the user only if the map contains this particular handler, preventing a duplicate connection from accidentally removing the original connection.
                if (username != null) {
                    onlineClients.remove(username, this);
                }
                socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

    }

    //for group 
    /* void sendMessageToAll(String msg){
        // for(ChatHandler ch : clientsVector)
        for(int i=0 ; i<clientsVector.size() ; i++){
            try {
                clientsVector.get(i).dos.writeUTF(msg);
            } catch (IOException ex) {
                System.getLogger(ChatHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
 }
 }*/
    private synchronized void sendMessage(
        String type, String conversationId,
        String sender, String message) throws IOException {

    dos.writeUTF(type);
    dos.writeUTF(conversationId);
    dos.writeUTF(sender);
    dos.writeUTF(message);
    dos.flush();
}
}
