/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.CategoryService;
import java.sql.SQLException;

/**
 *
 * @author mohme
 */
public class CatalogActionHandler {
    
    private final CategoryService catalogService = new CategoryService();

    public Response getCatalog(Request request) throws SQLException {
        return new Response(true, "OK", JsonUtil.toJson(catalogService.getCatalog()));
    }
    
}
