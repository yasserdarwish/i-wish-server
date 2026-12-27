/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.DAO.WishDAO;
import com.iwish.model.Response;
import com.iwish.model.Wish;
import com.iwish.util.JsonUtil;
import java.sql.SQLException;
import java.util.List;
import com.iwish.DAO.NotificationDAO;
import java.util.Map;

/**
 *
 * @author youss
 */
public class WishService {

    // Add an item to my wish list
    public static Response addWish(String username, int itemId)
            throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        if (itemId <= 0) {
            return new Response(false, "Invalid item", null);
        }

        try {
            boolean result = WishDAO.addWish(username, itemId);

            return new Response(result,
                    result ? "Added to your wish list"
                            : "This item is already in your wish list",
                    null);

        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {      // foreign key: the admin deleted the item
                return new Response(false, "This item no longer exists", null);
            }
            throw e;
        }
    }

    // Remove an item from my wish list
//    public static Response removeWish(String username, int itemId)
//            throws SQLException {
//
//        if (username == null || username.isBlank()) {
//            return new Response(false, "Invalid username", null);
//        }
//
//        if (itemId <= 0) {
//            return new Response(false, "Invalid item", null);
//        }
//
//        boolean result = WishDAO.removeWish(username, itemId);
//
//        return new Response(result,
//                result ? "Removed from your wish list"
//                       : "Cannot remove this wish. It was not found, or friends have already contributed",
//                null);
//    }
    public static Response removeWish(String username, int itemId)
            throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        if (itemId <= 0) {
            return new Response(false, "Invalid item", null);
        }

        Map<String, Double> contributors
                = WishDAO.removeWishAndGetContributors(username, itemId);

        if (contributors == null) {
            return new Response(false, "Wish not found", null);
        }

        for (Map.Entry<String, Double> contributor : contributors.entrySet()) {

            try {
                NotificationDAO.create(
                        contributor.getKey(),
                        username + " removed a wish you contributed to."
                        + " Your refund amount is $"
                        + String.format("%.2f", contributor.getValue())
                        + ".",
                        "Contribution",
                        null
                );
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return new Response(true, "Removed from your wish list", null);
    }

    // Get my wish list with the item details
    public static Response getMyWishes(String username) throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        List<Wish> wishes = WishDAO.getByUser(username);

        JsonObject data = new JsonObject();
        data.add("wishes", JsonUtil.toJsonTree(wishes));

        return new Response(true, "Wishes retrieved successfully", data);
    }

    // Get only the item ids in my wish list (for the "Added" tag in the add dialog)
    public static Response getWishItemIds(String username) throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        List<Integer> itemIds = WishDAO.getWishItemIds(username);

        JsonObject data = new JsonObject();
        data.add("itemIds", JsonUtil.toJsonTree(itemIds));

        return new Response(true, "Wish item ids retrieved successfully", data);
    }

}
