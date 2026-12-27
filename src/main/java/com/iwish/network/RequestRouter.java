/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.google.gson.JsonObject;
import com.iwish.model.Item;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.service.FriendshipService;
import com.iwish.service.ItemService;
import java.sql.SQLException;
import com.iwish.model.User;
import com.iwish.service.AuthService;
import com.iwish.service.NotificationService;
import com.iwish.service.WishService;
import com.iwish.util.JsonUtil;
import com.iwish.service.ChatService;
import com.google.gson.JsonElement;
import com.iwish.service.ContributionService;

/**
 *
 * @author Yasser
 */
public class RequestRouter {

    public static Response router(Request request) {
        switch (request.getType()) {

            // ================= ITEMS =================
            case GET_ALL_ITEMS: {
                try {
                    return ItemService.getAllItems();
                } catch (SQLException ex) {
                    System.getLogger(RequestRouter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return new Response(
                            false,
                            "Failed to fetch items",
                            null
                    );
                }
            }

            case ADD_ITEM: {
                JsonObject data = request.getData();

                Item item = JsonUtil.fromJson(
                        data.get("item"),
                        Item.class
                );

                try {
                    return ItemService.addItem(item);
                } catch (SQLException ex) {
                    System.getLogger(RequestRouter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return new Response(
                            false,
                            "Failed to add item",
                            null
                    );
                }
            }
            case UPDATE_ITEM: {
                JsonObject data = request.getData();

                Item item = JsonUtil.fromJson(
                        data.get("item"),
                        Item.class
                );

                return ItemService.updateItem(item);
            }

            case DELETE_ITEM: {
                JsonObject data = request.getData();

                Item item = JsonUtil.fromJson(
                        data.get("item"),
                        Item.class
                );

                try {
                    return ItemService.deleteItem(item.getId());
                } catch (SQLException ex) {
                    System.getLogger(RequestRouter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return new Response(
                            false,
                            "Failed to delete item",
                            null
                    );
                }
            }

            // ================= FRIENDSHIP =================
            case SEND_FRIEND_REQUEST: {
                JsonObject data = request.getData();

                String requester = data.get("requester").getAsString();
                String receiver = data.get("receiver").getAsString();

                try {
                    return FriendshipService.sendRequest(requester, receiver);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to send friend request", null);
                }
            }

            case ACCEPT_FRIEND_REQUEST: {
                JsonObject data = request.getData();

                String requester = data.get("requester").getAsString();
                String receiver = data.get("receiver").getAsString();

                try {
                    return FriendshipService.acceptRequest(requester, receiver);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to accept friend request", null);
                }
            }

            case REJECT_FRIEND_REQUEST: {
                JsonObject data = request.getData();

                String requester = data.get("requester").getAsString();
                String receiver = data.get("receiver").getAsString();

                try {
                    return FriendshipService.rejectRequest(requester, receiver);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to reject friend request", null);
                }
            }

            case REMOVE_FRIEND: {
                JsonObject data = request.getData();

                String requester = data.get("requester").getAsString();
                String receiver = data.get("receiver").getAsString();

                try {
                    return FriendshipService.removeFriendship(requester, receiver);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to remove friend", null);
                }
            }

            case GET_FRIENDS: {
                JsonObject data = request.getData();
                //get this user friends
                String username = data.get("username").getAsString();

                try {
                    return FriendshipService.getFriends(username);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to fetch friends", null);
                }
            }
            case GET_FRIEND_REQUESTS: {
                try {
                    return FriendshipService.getFriendRequests(
                            request.getData().get("username").getAsString()
                    );
                } catch (SQLException ex) {
                    ex.printStackTrace();

                    return new Response(
                            false,
                            "Failed to fetch friend requests: " + ex.getMessage(),
                            null
                    );
                }
            }
            case SEARCH_USER: {

                JsonObject data = request.getData();

                String username = data.get("username").getAsString();

                String searchTerm = data.has("searchterm")
                        ? data.get("searchterm").getAsString()
                        : "";

                try {
                    return FriendshipService.getNotFriends(
                            username,
                            searchTerm
                    );

                } catch (SQLException ex) {

                    ex.printStackTrace();

                    return new Response(
                            false,
                            "Failed to fetch non-friends: " + ex.getMessage(),
                            null
                    );
                }
            }
            // ================= WISHLIST =================
            case GET_WISHLIST: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();

                try {
                    return WishService.getMyWishes(username);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to fetch wishes", null);
                }
            }

            case GET_WISHLIST_ITEMS_IDS: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();

                try {
                    return WishService.getWishItemIds(username);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to fetch wish items", null);
                }
            }

            case ADD_WISHLIST_ITEM: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();
                int itemId = data.get("itemId").getAsInt();

                try {
                    return WishService.addWish(username, itemId);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to add wish", null);
                }
            }

            case REMOVE_WISHLIST_ITEM: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();
                int itemId = data.get("itemId").getAsInt();

                try {
                    return WishService.removeWish(username, itemId);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Failed to remove wish", null);
                }
            }

            // ================= CONTRIBUTIONS =================
            case CONTRIBUTE_TO_ITEM: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();
                int wishId = data.get("wishId").getAsInt();
                double amount = data.get("amount").getAsDouble();

                try {
                    return ContributionService.contribute(username, wishId, amount);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Could not save your contribution", null);
                }
            }

            case GET_CONTRIBUTIONS: {
                JsonObject data = request.getData();
                int wishId = data.get("wishId").getAsInt();

                try {
                    return ContributionService.getContributions(wishId);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    return new Response(false, "Could not load contributions", null);
                }
            }

            // ================= AUTH =================
            case REGISTER: {
                User user = JsonUtil.fromJson(request.getData(), User.class);
                return AuthService.register(user);
            }
            case LOGIN: {
                User user = JsonUtil.fromJson(request.getData(), User.class);
                return AuthService.signin(user);
            }
            // ================= Notification =================
            case GET_NOTIFICATIONS: {
                User user = JsonUtil.fromJson(request.getData(), User.class);
                return NotificationService.getNotifications(user);
            }
            case MARK_NOTIFICATION_READ: {

            }
            default:

                return new Response(false, "Request Failed", null);

        }
    }
    // ================= CHAT =================

    public static Response router(Request request, ClientHandler handler) {

        if (request == null || request.getType() == null) {
            return new Response(false, "Invalid request", null);
        }

        switch (request.getType()) {
            case GET_GROUPS: {

                if (handler.getUsername() == null) {
                    return new Response(false, "Unauthorized", null);
                }

                return ChatService.getGiftChats(handler.getUsername());
            }

            case GET_GROUP_MESSAGES: {

                if (handler.getUsername() == null) {
                    return new Response(false, "Unauthorized", null);
                }

                JsonObject data = request.getData();

                if (data == null
                        || !data.has("groupId")
                        || !data.get("groupId").isJsonPrimitive()
                        || !data.get("groupId").getAsJsonPrimitive().isString()
                        || data.get("groupId").getAsString().isBlank()) {

                    return new Response(false, "Invalid group ID", null);
                }

                return ChatService.getGroupMessages(
                        handler.getUsername(),
                        data.get("groupId").getAsString()
                );
            }
            case LOGIN: {

                if (handler.getUsername() != null) {
                    return new Response(false, "Already logged in", null);
                }

                Response response = router(request);

                if (!response.isSuccess()) {
                    return response;
                }

                User authenticatedUser = JsonUtil.fromJson(
                        response.getData(),
                        User.class
                );

                if (authenticatedUser == null
                        || authenticatedUser.getUserName() == null
                        || authenticatedUser.getUserName().isBlank()) {
                    return new Response(false, "Invalid authenticated user", null);
                }

                if (!handler.registerUser(authenticatedUser.getUserName())) {
                    return new Response(false, "User already connected", null);
                }

                return response;
            }
            case LOGOUT: {
                handler.unregisterUser();
                return new Response(true, "Signed out", null);
            }
            case GET_PRIVATE_MESSAGES: {

                if (handler.getUsername() == null) {
                    return new Response(false, "Not logged in", null);
                }

                if (!isValidField(request.getData(), "destination")) {
                    return new Response(false, "Invalid destination", null);
                }

                return ChatService.getPrivateMessages(
                        handler.getUsername(),
                        request.getData().get("destination").getAsString()
                );
            }
            case SEND_PRIVATE_MESSAGE:

                if (handler.getUsername() == null) {
                    return new Response(false, "Not logged in", null);
                }

                if (!isValidField(request.getData(), "destination")
                        || !isValidField(request.getData(), "message")) {
                    return new Response(false,
                            "Invalid private message data", null);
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
                    return new Response(false,
                            "Invalid group message data", null);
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

                Response response = router(request);
                if (response.isSuccess()) {
                    pushEvent(request, handler);
                }
                return response;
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

    private static void pushEvent(Request request, ClientHandler handler) {
        switch (request.getType()) {

            case ADD_ITEM:
            case UPDATE_ITEM:
            case DELETE_ITEM:
                ServerManager.broadcast(event("ItemCatalog_CHANGED"));
                break;
            case SEND_FRIEND_REQUEST:
            case ACCEPT_FRIEND_REQUEST:
            case REJECT_FRIEND_REQUEST:
            case REMOVE_FRIEND: {
                String a = request.getData().get("requester").getAsString();
                String b = request.getData().get("receiver").getAsString();
                // notify both
                ServerManager.sendTo(a, event("FRIENDS_CHANGED"));
                ServerManager.sendTo(b, event("FRIENDS_CHANGED"));
                break;
            }
            case ADD_WISHLIST_ITEM:
            case REMOVE_WISHLIST_ITEM:
            case CONTRIBUTE_TO_ITEM:
                ServerManager.broadcast(event("WISHLIST_CHANGED"));
                ServerManager.broadcast(event("NOTIFICATIONS_CHANGED"));
                break;
            default:
                break;
        }
    }

    private static Response event(String name) {
        JsonObject data = new JsonObject();
        data.addProperty("event", name);
        return new Response(true, name, data);
    }
}
