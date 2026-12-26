/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import static com.iwish.Database.Database.getConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author youss
 */
public class WishDAO {
    public static boolean addWish(String username, int itemId) throws SQLException {
    String sql = "INSERT INTO WISH (USERNAME, ITEM_ID, COLLECTED_AMOUNT, STATUS) VALUES (?, ?, 0, 'open')";
    try (Connection c = getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, username);
        ps.setInt(2, itemId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        if ("23505".equals(e.getSQLState())) {
            return false;
        }
        throw e;
    }
}
    
    
   /* public static boolean addWish(String username, int itemId) throws SQLException {
        String sql = "INSERT INTO WISH (USERNAME, ITEM_ID, COLLECTED_AMOUNT, STATUS) VALUES (?, ?, 0, 'PENDING')";
      try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
         ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }*/
    
    
    
    /*
    public static boolean addWish(String username, int itemId) throws SQLException {
    String nextIdSql = "SELECT COALESCE(MAX(ID), 0) + 1 FROM WISH";
    String insertSql = "INSERT INTO WISH (ID, USERNAME, ITEM_ID, COLLECTED_AMOUNT, STATUS) VALUES (?, ?, ?, 0, 'PENDING')";

    try (Connection c = getConnection()) {
        int nextId = 1;
        try (PreparedStatement psId = c.prepareStatement(nextIdSql);
             ResultSet rs = psId.executeQuery()) {
            if (rs.next()) {
                nextId = rs.getInt(1);
            }
        }

        try (PreparedStatement ps = c.prepareStatement(insertSql)) {
            ps.setInt(1, nextId);
            ps.setString(2, username);
            ps.setInt(3, itemId);
            return ps.executeUpdate() > 0;
        }
    }
}

*/
    
    
    
    
    
    
    public static void createWishlist(String username, String name) throws SQLException {
        String sql = "INSERT INTO WISHLIST (USERNAME, NAME) VALUES (?, ?)";
        try (Connection c = getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
       ps.setString(1, username);
          ps.setString(2, name);
            ps.executeUpdate();
        }
    }
    
 public static boolean removeWish(String username, int itemId) throws SQLException {
    String sql = "DELETE FROM WISH WHERE USERNAME = ? AND ITEM_ID = ?";
    try (Connection c = getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, username);
        ps.setInt(2, itemId);
        return ps.executeUpdate() > 0;
    }
}
    
    
/*
    public static List<Integer> getWishItemIds(String username) throws SQLException {
      List<Integer> ids = new ArrayList<>();
      String sql = "SELECT ITEM_ID FROM WISH WHERE USERNAME = ?";
        try (Connection c = getConnection();
            PreparedStatement ps = c.prepareStatement(sql)) {
         ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
              while (rs.next()) {
                    ids.add(rs.getInt("ITEM_ID"));
                }
            }
        }
        return ids;
    }
    */
    
    public static List<Integer> getWishItemIds(String username) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT DISTINCT ITEM_ID FROM WISH WHERE USERNAME = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("ITEM_ID"));
                }
            }
        }
        return ids;
    }
    
    
    
    public static Map<Integer, Double> getWishCollectedAmounts(String username) throws SQLException {
       Map<Integer, Double> amounts = new HashMap<>();
        String sql = "SELECT ITEM_ID, COALESCE(MAX(COLLECTED_AMOUNT), 0) AS COLLECTED "
                   + "FROM WISH WHERE USERNAME = ? GROUP BY ITEM_ID";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    amounts.put(rs.getInt("ITEM_ID"), rs.getDouble("COLLECTED"));
                }
            }
        }
        return amounts;
    }
    
    
    
    
    
    
    
}
