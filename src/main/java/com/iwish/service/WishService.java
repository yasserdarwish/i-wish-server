/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.iwish.DAO.WishDAO;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author youss
 */
public class WishService {
    
    public static void createWishlist(String username, String name) throws SQLException {
        WishDAO.createWishlist(username, name);
    }

    public static boolean addWish(String username, int itemId) throws SQLException {
        return WishDAO.addWish(username, itemId);
    }

    public static void removeWish(String username, int itemId) throws SQLException {
         WishDAO.removeWish(username, itemId);
    }

    public static List<Integer> getWishItemIds(String username) throws SQLException {
        return WishDAO.getWishItemIds(username);
    }
    
    
}
