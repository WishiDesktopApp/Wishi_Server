/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.database.DBConnection;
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
public class ItemDAO {

    private static final String SELECT_ALL = "SELECT item_id, name, price, description, image_data, category_id "
            + "FROM ITEM ORDER BY item_id";
    private static final String UPDATE_ITEM = "UPDATE ITEM SET name = ?, price = ?, description = ?, image_data = ?, category_id = ? WHERE item_id = ?";

    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {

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

    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM ITEM WHERE item_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                ServerLogger.log("DB", "Deleted item #" + itemId);
            }
            return rowsAffected > 0;
        }
    }

    public boolean updateItem(Item item) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_ITEM)) {

            ps.setString(1, item.getName());
            ps.setBigDecimal(2, item.getPrice());
            ps.setString(3, item.getDescription());
            ps.setBytes(4, item.getImageData());
            ps.setInt(5, item.getCategoryId());
            ps.setInt(6, item.getItemId());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                ServerLogger.log("DB", "Updated item #" + item.getItemId()
                        + " (" + item.getName() + ", price=" + item.getPrice()
                        + ", categoryId=" + item.getCategoryId() + ")");
            }
            return rowsAffected > 0;
        }
    }

    public void insertItem(Item item) throws SQLException {
        String sql = "INSERT INTO ITEM (name, price, description, image_data, category_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setBigDecimal(2, item.getPrice());
            ps.setString(3, item.getDescription());
            ps.setBytes(4, item.getImageData());
            ps.setInt(5, item.getCategoryId());
            ps.executeUpdate();
            ServerLogger.log("DB", "Inserted item: " + item.getName()
                    + " (price=" + item.getPrice() + ", categoryId=" + item.getCategoryId() + ")");
        }
    }
}
