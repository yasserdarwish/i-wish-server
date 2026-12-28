/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import static com.iwish.Database.Database.getConnection;
import com.iwish.model.Item;
import com.iwish.model.Wish;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 *
 * @author youss
 */
public class WishDAO {

    public static boolean addWish(String username, int itemId) throws SQLException {
        String sql = "INSERT INTO WISH (USERNAME, ITEM_ID, COLLECTED_AMOUNT, STATUS) VALUES (?, ?, 0, 'open')";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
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
    // added to get wishlist directly

    public static List<Wish> getByUser(String username) throws SQLException {
        List<Wish> list = new ArrayList<>();
        String sql = "SELECT w.id, w.username, w.item_id, w.collected_amount, w.status, "
                + "       i.name, i.price, i.image, i.path "
                + "FROM Wish w JOIN Item i ON i.id = w.item_id "
                + "WHERE w.username = ? "
                + "ORDER BY w.id DESC";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getBytes("image"),
                            rs.getString("path"));

                    list.add(new Wish(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getInt("item_id"),
                            rs.getDouble("collected_amount"),
                            rs.getString("status"),
                            item));
                }
            }
        }
        return list;
    }

    // edited to return boolean
    public static boolean removeWish(String username, int itemId) throws SQLException {
        String sql = "DELETE FROM WISH WHERE USERNAME = ? AND ITEM_ID = ?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public static List<Integer> getWishItemIds(String username) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT DISTINCT ITEM_ID FROM WISH WHERE USERNAME = ?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("ITEM_ID"));
                }
            }
        }
        return ids;
    }

    public static Map<String, Double> removeWishAndGetContributors(
            String username, int itemId) throws SQLException {

        Map<String, Double> contributors = new HashMap<>();

        try (Connection c = getConnection()) {

            c.setAutoCommit(false);

            try {
                int wishId;

                String sql = "SELECT id FROM Wish "
                        + "WHERE username = ? AND item_id = ? "
                        + "FOR UPDATE WITH RS";

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setInt(2, itemId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            c.rollback();
                            return null;
                        }

                        wishId = rs.getInt("id");
                    }
                }

                sql = "SELECT username, SUM(amount) AS total\n"
                        + "FROM Contribution\n"
                        + "WHERE wish_id = ?\n"
                        + "GROUP BY username";

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, wishId);

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            contributors.put(
                                    rs.getString("username"),
                                    rs.getDouble("total")
                            );
                        }
                    }
                }

                sql = "DELETE FROM Wish WHERE id = ?";

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, wishId);
                    ps.executeUpdate();
                }

                c.commit();

                return contributors;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
