/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mohme
 */
public class CategoryDAO {

    private static final String SELECT_ALL
            = "SELECT category_id, name FROM CATEGORY ORDER BY category_id";
    private static final String INSERT_QUERY = "INSERT INTO CATEGORY (name) VALUES (?)";

    private static final String SELECT_ITEMS
            = "SELECT item_id, name, price, description, image_data, category_id "
            + "FROM ITEM ORDER BY name";
    
    private static final String SELECT_AVAILABLE_ITEMS
            = "SELECT i.item_id, i.name, i.price, i.description, i.image_data, i.category_id "
            + "FROM ITEM i "
            + "WHERE NOT EXISTS ( "
            + "    SELECT 1 FROM WISH w "
            + "    JOIN WISH_LIST wl ON w.wish_list_id = wl.wish_list_id "
            + "    WHERE wl.user_id = ? AND w.item_id = i.item_id "
            + ") "
            + "ORDER BY i.name";

    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_ALL); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("name")));
            }
        }
        return categories;
    }

    public boolean addCategory(Category category) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(INSERT_QUERY)) {

            ps.setString(1, category.getName());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                ServerLogger.log("DB", "Added category: " + category.getName());
            }
            return rowsAffected > 0;
        }
    }

    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_ITEMS); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new Item(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("description"),
                        rs.getBytes("image_data"),
                        rs.getInt("category_id")));
            }
        }
        return items;
    }
    
    
     public List<Item> getAvailableItemsForUser(int userId) throws SQLException {
        List<Item> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_AVAILABLE_ITEMS)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapItem(rs));
                }
            }
        }
        return items;
    }

    private Item mapItem(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt("item_id"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getString("description"),
                rs.getBytes("image_data"),
                rs.getInt("category_id"));
    }

}
