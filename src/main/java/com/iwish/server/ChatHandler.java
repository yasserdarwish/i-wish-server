/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Vector;

/**
 *
 * @author Lenovo
 */
public class ChatHandler extends Thread{
   private DataInputStream dis;
    private DataOutputStream dos;
    private String username;
    private Socket socket;
//for group    
// static Vector<ChatHandler> clientsVector =new Vector<ChatHandler>();

    public ChatHandler(Socket cs){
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
    public void run(){
      //  while(true){
            try {
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());
                username = dis.readUTF();
                System.out.println(username + " connected");
                dos.writeUTF("Connection successful");
                dos.flush();
                //String str = dis.readUTF();//blocking , we don't want to block the entire server , so we put it in a thread on its own
                //for group 
                // sendMessageToAll(str);
            } catch (IOException ex) {
                  ex.printStackTrace();//change for later , all exceptions must be handled better without all the log 
            }
            finally {
        try {
            socket.close();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
//}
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
}