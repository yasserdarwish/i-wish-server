/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import static com.iwish.Database.Database.getConnection;
import com.iwish.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author malak
 */
public class ItemDAO {

    // READ
    public static List<Item> getAll() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT id, name, price, image, path FROM Item";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("image"),
                        rs.getString("path")));      // null in DB -> null in Java
            }
        }
        return list;
    }

    // CREATE
    public static void insert(Item i) throws SQLException {
        String sql = "INSERT INTO Item(name,price, image, path) VALUES(?,?,?,?)";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setDouble(2, i.getPrice());
            ps.setString(3, i.getImage());
            ps.setString(4, i.getPath());        // null
            ps.executeUpdate();
        }
    }

    // UPDATE: only if the item is not in any wish list
    public static boolean update(Item i) throws SQLException {
        String sql = "UPDATE Item SET name=?, price=?, image=? "
                + "WHERE id=? "
                + "AND NOT EXISTS (SELECT 1 FROM Wish WHERE item_id=?)";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setDouble(2, i.getPrice());
            ps.setString(3, i.getImage());
            ps.setInt(4, i.getId());
            ps.setInt(5, i.getId());
            return ps.executeUpdate() > 0;   // false = nothing was updated
        }
        
    }

    // DELETE
    public static void delete(int id) throws SQLException {
        String sql = "DELETE FROM Item WHERE id = ?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

}
