/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.iwish.model.Request;
import com.iwish.model.Response;

/**
 *
 * @author Yasser
 */
public class RequestRouter {
   
    public static Response router(Request request){
        switch (request.getType()){
            default:
                return new Response(false, "Request Failed", null);
        }
    }
    
}
