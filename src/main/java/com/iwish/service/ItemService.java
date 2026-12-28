/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.service;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.iwish.DAO.ItemDAO;
import com.iwish.model.Item;
import com.iwish.model.Response;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author malak
 */
public class ItemService {
        private static final Gson gson = new Gson();
        public static Response getAllItems() throws SQLException {
        try {
            List<Item> items = ItemDAO.getAll();

            JsonObject data = new JsonObject();
            data.add("items", gson.toJsonTree(items));

            return new Response(true, "Items retrieved successfully", data);

        } catch (SQLException e) {
            return new Response(false, "Failed to retrieve items: ", null);
        }
        
    }

    public static Response addItem(Item item) throws SQLException {
          try {
            ItemDAO.insert(item);

            JsonObject data = new JsonObject();
            data.add("item", gson.toJsonTree(item));

            return new Response(true, "Item added successfully", data);

        } catch (SQLException e) {
            System.out.println(e);
            return new Response(false, "Failed to add item: ", null);
        }
    }

   public static Response updateItem(Item item) {
    try {
        if (!ItemDAO.update(item)) {
            return new Response(false,
                    "This item is in someone's wish list, so it cannot be edited.",
                    null);
        }

        JsonObject data = new JsonObject();
        data.add("item", gson.toJsonTree(item));
        return new Response(true, "Item updated successfully", data);

    } catch (SQLException e) {
        e.printStackTrace();
        return new Response(false,
                "Unable to edit the item due to a database error.",
                null);
    }
}

    public static Response deleteItem(int id) throws SQLException {
      try {
        ItemDAO.delete(id);

        JsonObject data = new JsonObject();
        data.addProperty("id", id);

        return new Response(true, "Item deleted successfully", data);

    } catch (SQLException e) {

        if ("23503".equals(e.getSQLState())) {
            return new Response(false,
                    "This item is in someone's wish list, so it cannot be deleted.",
                    null);
        }

        return new Response(false,
                "Unable to delete the item due to a database error.",
                null);
    }
   }
}

