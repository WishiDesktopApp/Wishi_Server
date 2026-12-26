/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.network;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.BinaryDataStrategy;

/**
 *
 * @author mohme
 */
public class JsonUtil {
    
    //private static final Jsonb JSONB = JsonbBuilder.create();
    private static final Jsonb JSONB = JsonbBuilder.create(
    new JsonbConfig().withBinaryDataStrategy(BinaryDataStrategy.BASE_64)
);

    private JsonUtil() {}

    public static String toJson(Object object) {
        return JSONB.toJson(object);
    }

    public static <T> T fromJson(String json, Class<T> type) {
        return JSONB.fromJson(json, type);
    }
    
}
