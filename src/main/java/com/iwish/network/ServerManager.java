/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Yasser
 */
public class ServerManager {

    private ServerSocket serverSocket;
    private boolean running = false;
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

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

                        ClientHandler handler = new ClientHandler(clientSocket);
                        Thread clientThread = new Thread(handler);

                        clients.add(handler);
                        clientThread.setDaemon(true);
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

    public void stopServer() {

        if (!running) {
            return;
        }

        running = false;

        try {
            serverSocket.close();
        } catch (IOException ex) {
            System.getLogger(ServerManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        for (ClientHandler handler : clients) {
            handler.close();
        }
        clients.clear();
    }

    public boolean isRunning() {
        return running;
    }

    static void removeClient(ClientHandler handler) {
        clients.remove(handler);
    }
}
