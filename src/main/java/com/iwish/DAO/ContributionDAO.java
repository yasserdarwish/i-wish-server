package com.iwish.DAO;

import static com.iwish.Database.Database.getConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Everything that touches the Contribution table, plus the wish update that has
 * to happen with it. The two writes share one transaction, so a contribution
 * can never be saved without the wish amount moving with it.
 *
 * @author Yasser
 */
public class ContributionDAO {

    public static class Result {

        public boolean ok;
        public String error;
        public int wishId;
        public String owner;
        public String itemName;
        public double price;
        public double collected;
        public String status;
        public boolean funded;
    }

    public static Result contribute(int wishId, String username, double amount) throws SQLException {

        Connection c = getConnection();
        Result result = new Result();
        result.wishId = wishId;

        try {
            c.setAutoCommit(false);

            String owner;
            int itemId;
            double collected;
            String status;

            // Lock the wish row first. Two people contributing at the same
            // moment now queue up here instead of both reading 60 and both
            // writing 75.
            String lockSql = "SELECT username, item_id, collected_amount, status "
                    + "FROM Wish WHERE id = ? FOR UPDATE WITH RS";

            try (PreparedStatement ps = c.prepareStatement(lockSql)) {
                ps.setInt(1, wishId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        result.error = "This wish no longer exists";
                        return result;
                    }
                    owner = rs.getString("username");
                    itemId = rs.getInt("item_id");
                    collected = rs.getDouble("collected_amount");
                    status = rs.getString("status");
                }
            }

            if (!"open".equalsIgnoreCase(status)) {
                result.error = "This wish is already fully funded";
                return result;
            }

            if (owner.equalsIgnoreCase(username)) {
                result.error = "You cannot contribute to your own wish";
                return result;
            }

            double price;
            String itemName;

            try (PreparedStatement ps = c.prepareStatement("SELECT name, price FROM Item WHERE id = ?")) {
                ps.setInt(1, itemId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        result.error = "This item no longer exists";
                        return result;
                    }
                    itemName = rs.getString("name");
                    price = rs.getDouble("price");
                }
            }

            double remaining = Math.max(price - collected, 0);

            if (amount <= 0) {
                result.error = "Enter an amount greater than zero";
                return result;
            }

            if (amount > remaining + 0.0001) {
                result.error = String.format("Only $%.2f is still needed", remaining);
                return result;
            }

            String insertSql = "INSERT INTO Contribution (wish_id, username, amount) VALUES (?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(insertSql)) {
                ps.setInt(1, wishId);
                ps.setString(2, username);
                ps.setDouble(3, amount);
                ps.executeUpdate();
            }

            double newCollected = Math.min(collected + amount, price);
            boolean funded = newCollected >= price - 0.0001;
            String newStatus = funded ? "funded" : "open";

            String updateSql = "UPDATE Wish SET collected_amount = ?, status = ? WHERE id = ?";
            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setDouble(1, funded ? price : newCollected);
                ps.setString(2, newStatus);
                ps.setInt(3, wishId);
                ps.executeUpdate();
            }

            c.commit();

            result.ok = true;
            result.owner = owner;
            result.itemName = itemName;
            result.price = price;
            result.collected = funded ? price : newCollected;
            result.status = newStatus;
            result.funded = funded;

            return result;

        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException ignored) {
            }
            throw e;

        } finally {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                c.close();
            } catch (SQLException ignored) {
            }
        }
    }

    /**
     * Everyone who chipped in on one wish, newest first.
     */
    public static java.util.List<String[]> getByWish(int wishId) throws SQLException {

        java.util.List<String[]> list = new java.util.ArrayList<>();

        String sql = "SELECT username, amount FROM Contribution WHERE wish_id = ? ORDER BY id DESC";

        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("username"),
                        String.valueOf(rs.getDouble("amount"))
                    });
                }
            }
        }
        return list;
    }
}
