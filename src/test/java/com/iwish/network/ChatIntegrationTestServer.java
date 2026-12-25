package com.iwish.network;

import com.iwish.network.ClientHandler;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetAddress;
import java.io.IOException;

public class ChatIntegrationTestServer {

    public static void main(String[] args) {

        String[] usernames = {"sama", "omar", "nour"};
        try (ServerSocket server = new ServerSocket(
                5005, 2, InetAddress.getByName("127.0.0.1"))) {

            for (String username : usernames) {

                System.out.println("Waiting for " + username);

                Socket socket = server.accept();

                ClientHandler handler = new ClientHandler(socket);

                handler.registerUser(username);

                new Thread(handler).start();

                System.out.println(username + " connected");
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
