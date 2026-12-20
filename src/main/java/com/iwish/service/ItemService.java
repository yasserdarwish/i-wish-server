/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;

import com.iwish.DAO.ItemDAO;
import com.iwish.model.Item;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author malak
 */
public class ItemService {
        public static List<Item> getAllItems() throws SQLException {
        return ItemDAO.getAll();
    }

    public static void addItem(Item item) throws SQLException {
        ItemDAO.insert(item);
    }

    public static void updateItem(Item item) throws SQLException {
        ItemDAO.update(item);
    }

    public static void deleteItem(int id) throws SQLException {
        ItemDAO.delete(id);
    }
}
