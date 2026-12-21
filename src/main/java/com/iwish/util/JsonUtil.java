/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.util;

import com.google.gson.Gson;

/**
 *
 * @author Yasser
 */
public class JsonUtil {
    private static Gson gson = new Gson();
    
    public static String toJson(Object object){
        return gson.toJson(object);
    }
    
    public static <T> T fromJson(String json, Class<T> type){
        return gson.fromJson(json, type);
    }
}
