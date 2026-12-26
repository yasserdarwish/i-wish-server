/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.iwish.DAO.WishDAO;
import com.iwish.model.Item;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.service.FriendshipService;
import com.iwish.service.ItemService;
import java.sql.SQLException;
import com.iwish.model.User;
import com.iwish.service.AuthService;
import com.iwish.service.WishService;
import com.iwish.util.JsonUtil;
import java.util.List;
import java.util.Map;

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

                try {
                    return ItemService.updateItem(item);
                } catch (SQLException ex) {
                    System.getLogger(RequestRouter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return new Response(
                            false,
                            "Failed to update item",
                            null
                    );
                }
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
                    System.getLogger(RequestRouter.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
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

            case CREATE_WISHLIST: {
                JsonObject data = request.getData();

                String username = data.get("username").getAsString();
                String name = data.has("name") ? data.get("name").getAsString() : "Default";
                try {
                    WishService.createWishlist(username, name);
                    return new Response(true, "Wishlist created", null);
                } catch (SQLException e) {
                    return new Response(false, e.getMessage(), null);
                }
            }
            case ADD_WISHLIST_ITEM: {
                JsonObject data = request.getData();

                if (data == null || !data.has("username") || !data.has("itemId")) {
                    return new Response(false, "Missing username or itemId", null);
                }
                String username = data.get("username").getAsString();
                int itemId = data.get("itemId").getAsInt();
                try {
                    boolean added = WishDAO.addWish(username, itemId);
                    if (added) {
                        return new Response(true, "Added to wishlist", null);
                    }
                    return new Response(false, "Could not add item to wishlist", null);
                } catch (SQLException e) {
                    e.printStackTrace();
                    return new Response(false, "Database error: " + e.getMessage(), null);
                }
            }

           case GET_WISHLIST: {
    JsonObject data = request.getData();

    if (data == null || !data.has("username")) {
        return new Response(false, "Missing username", null);
    }
    String username = data.get("username").getAsString();

    try {
        List<Integer> itemIds = WishDAO.getWishItemIds(username);
        Map<Integer, Double> collectedMap = WishDAO.getWishCollectedAmounts(username);

        // just to test error
        System.out.println("[SERVER] GET_WISHLIST user=" + username + " ids=" + itemIds);

        JsonArray idsArray = new JsonArray();
        JsonObject collectedObj = new JsonObject();
        for (Integer id : itemIds) {
            idsArray.add(id);
            collectedObj.addProperty(String.valueOf(id), collectedMap.getOrDefault(id, 0.0));
        }

        JsonObject resData = new JsonObject();
        resData.add("itemIds", idsArray);
        resData.add("collectedAmounts", collectedObj);
        return new Response(true, "Wishlist loaded", resData);
    } catch (SQLException e) {
        e.printStackTrace();
        return new Response(false, "Database error: " + e.getMessage(), null);
    }
}

            case REMOVE_WISHLIST_ITEM: {
                JsonObject data = request.getData();

                if (data == null || !data.has("username") || !data.has("itemId")) {
                    return new Response(false, "Missing username or itemId", null);
                }

                String username = data.get("username").getAsString();
                int itemId = data.get("itemId").getAsInt();
                try {
                    boolean removed = WishDAO.removeWish(username, itemId);
                    if (removed) {
                        return new Response(true, "Removed", null);
                    }
                    return new Response(false, "Could not remove item from wishlist", null);
                } catch (SQLException e) {
                    e.printStackTrace();
                    return new Response(false, "Database error: " + e.getMessage(), null);
                }
            }

            default:
                return new Response(false, "Request Failed", null);

        }
    }
}
