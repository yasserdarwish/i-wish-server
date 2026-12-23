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
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        
        try {
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            
            String json;
            
            while ((json = input.readLine()) != null){
                Request request = JsonUtil.fromJson(json, Request.class);
                Response response = RequestRouter.router(request);
                
                output.println(JsonUtil.toJson(response));
            }
            
        } catch (IOException ex) {
            //System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            System.out.println("Client disconnected.");
        }finally{
            try {
                socket.close();
            } catch (IOException ex) {
                //System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                  System.err.println("Error closing client socket.");
            }
        }
    }
    
}
