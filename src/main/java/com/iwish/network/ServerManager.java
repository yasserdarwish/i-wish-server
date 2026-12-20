/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author Yasser
 */
public class ServerManager {

    private ServerSocket serverSocket;
    private boolean running = false;

    public void startServer() {

        if (running) {
            return;
        }

        try {
            serverSocket = new ServerSocket(5005);
            
            running = true;

            Thread serverThread = new Thread(() -> {
                System.out.println("Server Started");

                while (running) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        
                        Thread clientThread = new Thread(new ClientHandler(clientSocket));
                        
                        clientThread.start();
                    } catch (IOException ex) {
                        //System.getLogger(ServerManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                        System.out.println("Socket closed");
                    }
                }
            });
            serverThread.start();
        } catch (IOException ex) {
            running = false;
            System.getLogger(ServerManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    public void stopServer(){
        
        if (!running){
            return;
        }
        
        running = false;
        
        try {
            serverSocket.close();
        } catch (IOException ex) {
            System.getLogger(ServerManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    public boolean isRunning(){
        return running;
    }
}
