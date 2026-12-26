/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.DAO.UserDAO;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.util.JsonUtil;
import java.sql.SQLException;

/**
 *
 * @author Yasser
 */
public class AuthService {
    
    public static Response register(User user){
            
        try {
            UserDAO.register(user);
            JsonObject data = new JsonObject();
            data = JsonUtil.toJsonTree(user).getAsJsonObject();
            return new Response(true, "User successfully Resgistered", data);
        } catch (SQLException ex) {
            return new Response(false, "User is already Exist", null);
        }
    }
    
    public static Response signin(User user){
        
        try {
            User newUser = UserDAO.signin(user);
            if (newUser == null){
                return new Response(false, "User doesn't exist", null);
            }
            JsonObject data = new JsonObject();
            data = JsonUtil.toJsonTree(newUser).getAsJsonObject();
            return new Response(true, "User successfully Resgistered", data);
        } catch (SQLException ex) {
            return new Response(false, "Couldn't connect to database", null);
        }   
    }
}