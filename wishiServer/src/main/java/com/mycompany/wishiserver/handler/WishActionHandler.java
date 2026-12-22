/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.model.WishCardData;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.WishService;
import java.sql.SQLException;
import java.util.Optional;

/**
 *
 * @author mohme
 */
public class WishActionHandler {
    
    private final WishService wishService = new WishService();

    public Response getRandomWish(Request request) throws SQLException {
        Optional<WishCardData> wish = wishService.getRandomWish();
        if (wish.isEmpty()) {
            // not an error: there is simply nothing to show
            return new Response(true, "No wishes found.", null);
        }
        return new Response(true, "OK", JsonUtil.toJson(wish.get()));
    }
    
}
