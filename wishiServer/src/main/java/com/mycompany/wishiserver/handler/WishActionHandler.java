/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.WishCardData;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.WishService;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author mohme
 */
public class WishActionHandler {

    private final WishService wishService = new WishService();

    public Response getMyWishes(int userId) {
        try {
            return new Response(true, "OK", JsonUtil.toJson(wishService.getWishesForUser(userId)));
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to load wishes of user #" + userId + ": " + ex.getMessage());
            return new Response(false, "Could not load your wish list.", null);
        }
    }

    public Response addWish(int userId, Request request) {
        Integer itemId = parseId(request.getData());
        if (itemId == null) {
            return new Response(false, "Invalid product.", null);
        }
        try {
            if (!wishService.addWish(userId, itemId)) {
                return new Response(false, "This product is already in your wish list.", null);
            }
            return new Response(true, "Product added successfully.", null);
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to add item #" + itemId + " for user #" + userId
                    + ": " + ex.getMessage());
            return new Response(false, "Could not add the product.", null);
        }
    }

//    private Integer parseItemId(String data) {
//        if (data == null) {
//            return null;
//        }
//        try {
//            return Integer.valueOf(data.trim());
//        } catch (NumberFormatException ex) {
//            return null;
//        }
//    }

    public Response removeWish(int userId, Request request) {
        Integer wishId = parseId(request.getData());
        if (wishId == null) {
            return new Response(false, "Invalid wish.", null);
        }
        try {
            if (!wishService.removeWish(userId, wishId)) {
                return new Response(false,
                        "This item can't be removed. Your friends may already be contributing to it.", null);
            }
        } catch (SQLException ex) {
            System.getLogger(WishActionHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return new Response(true, "Wish removed successfully.", null);
    }

    private Integer parseId(String data) {
        if (data == null) {
            return null;
        }
        try {
            return Integer.valueOf(data.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

}
