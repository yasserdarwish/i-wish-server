/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.service.ChatService;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

/**
 *
 * @author Yasser
 */
public class RequestRouter {

    public static Response router(Request request) {
        switch (request.getType()) {
            default:
                return new Response(false, "Request Failed", null);
        }
    }

    //chat needs chat handler 
    public static Response router(Request request, ClientHandler handler) {
        if (request == null || request.getType() == null) {
            return new Response(false, "Invalid request", null);
        }
        switch (request.getType()) {

            case SEND_PRIVATE_MESSAGE:

                if (handler.getUsername() == null) {
                    return new Response(false, "Not logged in", null);
                }
                if (!isValidField(request.getData(), "destination")
                        || !isValidField(request.getData(), "message")) {

                    return new Response(false, "Invalid private message data", null);
                }
                String destination = request.getData()
                        .get("destination").getAsString();

                String message = request.getData()
                        .get("message").getAsString();

                return ChatService.sendPrivateMessage(
                        handler.getUsername(),
                        destination,
                        message
                );
            case SEND_GROUP_MESSAGE:
                if (!isValidField(request.getData(), "groupId")
                        || !isValidField(request.getData(), "message")) {

                    return new Response(false, "Invalid group message data", null);
                }
                if (handler.getUsername() == null) {
                    return new Response(false, "Not logged in", null);
                }

                String groupId = request.getData()
                        .get("groupId").getAsString();

                String groupMessage = request.getData()
                        .get("message").getAsString();

                return ChatService.sendGroupMessage(
                        handler.getUsername(),
                        groupId,
                        groupMessage
                );
            default:
                return router(request);
        }
    }

    private static boolean isValidField(JsonObject data, String key) {

        if (data == null) {
            return false;
        }

        JsonElement field = data.get(key);

        return field != null
                && field.isJsonPrimitive()
                && field.getAsJsonPrimitive().isString()
                && !field.getAsString().isBlank();
    }
}
