/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

import com.google.gson.JsonObject;
import com.iwish.model.Item;
import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.service.ItemService;
import com.iwish.util.JsonUtil;
import java.sql.SQLException;

/**
 *
 * @author Yasser
 */
public class RequestRouter {

    public static Response router(Request request) {
        switch (request.getType()) {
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
            default:
                return new Response(false, "Request Failed", null);
        }
    }

}
