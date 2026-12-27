/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.DAO.NotificationDAO;
import com.iwish.model.Notification;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.util.JsonUtil;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Yasser
 */
public class NotificationService {

    public static Response getNotifications(User user) {

        List<Notification> notifications;
        try {
            notifications = NotificationDAO.getNotifications(user.getUserName());

            if (notifications.isEmpty()) {
                return new Response(true, "You have no notifications", null);
            }

            JsonObject data = new JsonObject();

            data.add("notifications", JsonUtil.toJsonTree(notifications));

            return new Response(true, "You have " + notifications.size() + " Notifications", data);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return new Response(false, "Could not load notifications", null);
        }

    }
}
