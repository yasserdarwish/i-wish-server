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

/**
 *
 * @author Yasser
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    //Initialized value is visible to the other threads during our test.
    private volatile PrintWriter output;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    //keep messages seperate

    public synchronized boolean sendResponse(Response response) {

        if (output == null) {
            return false;
        }

        output.println(JsonUtil.toJson(response));
//return true if no errors 
//check error to detect problem since PrintWriter doesn't throw exceptions
        return !output.checkError();
    }
//allows other classes to identify which user made a request.

    public String getUsername() {
        return username;
    }
    //for later (login)

    public boolean registerUser(String username) {

        if (this.username != null) {
            return false;
        }

        if (OnlineClients.register(username, this)) {
            this.username = username;
            return true;
        }

        return false;
    }

    public void unregisterUser() {

        if (username != null) {
            OnlineClients.remove(username, this);
            username = null;
        }
    }

    @Override
    public void run() {

        try {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(),
                            StandardCharsets.UTF_8));

            output = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(),
                            StandardCharsets.UTF_8), true);
            String json;

            while ((json = input.readLine()) != null) {
                Request request = JsonUtil.fromJson(json, Request.class);
                // Response response = RequestRouter.router(request);
                Response response = RequestRouter.router(request, this);
                //  output.println(JsonUtil.toJson(response));
                sendResponse(response);
            }

        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } finally {
            unregisterUser();

            try {
                socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

}
