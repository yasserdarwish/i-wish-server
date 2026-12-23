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

/**
 *
 * @author Yasser
 */
public class AuthService {
    
    public static Response register(User user){
        User newUser = UserDAO.register(user);
        if (newUser == null){
            return new Response(false, "User is already Exist", null);
        }else{
            JsonObject data = new JsonObject();
            data.add("data", JsonUtil.toJsonTree(newUser));
            return new Response(true, "User successfully Resgistered", data);
        }
    }
    
    public static Response signin(User user){
        User newUser = UserDAO.signin(user);
        if (newUser == null){
            return new Response(false, "Invalid Email or Password", null);
        }else{
            JsonObject data = new JsonObject();
            data.add("data", JsonUtil.toJsonTree(newUser));
            return new Response(true, "User successfully Resgistered", data);
        }
    }
}
