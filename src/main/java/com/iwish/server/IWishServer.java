/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.iwish.server;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author Lenovo
 */
public class IWishServer {
    ServerSocket myServerSocket;
    //DataInputStream dis ;
    //PrintStream ps;

    public static void main(String[] args) {
        new IWishServer();
         
    }
    public IWishServer(){
        try{
            myServerSocket = new ServerSocket(5005);
            System.out.println("Server started on port 5005");
            while(true){
               // declare Socket s locally inside the loop because each connection has its own socket.
               Socket s = myServerSocket.accept();
               //s = myServerSocket.accept ();
               ChatHandler handler=new ChatHandler(s);
               handler.start();
            }
            //dis = new DataInputStream(s.getInputStream ());
            //ps = new PrintStream(s.getOutputStream ());
            //String msg = dis.readLine();//deprecated
            //System.out.println(msg);
            //ps.println("Data Received");

        }catch(IOException ex){
        ex.printStackTrace();
 }
}
}
