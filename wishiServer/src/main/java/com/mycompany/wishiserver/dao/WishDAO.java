/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.WishCardData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author mohme
 */
public class WishDAO {
    
    private static final String SELECT_ALL_IDS
            = "SELECT wish_id FROM WISH ORDER BY wish_id";

    // A wish + its item + the item's category. PURCHASE exists only for a revealed gift.
    private static final String SELECT_WISH_CARD
            = "SELECT w.wish_id, w.status, i.name AS item_name, i.price, i.description, "
            + "i.image_url, c.name AS category_name, p.wish_id AS purchase_wish_id "
            + "FROM WISH w "
            + "JOIN ITEM i ON w.item_id = i.item_id "
            + "JOIN CATEGORY c ON i.category_id = c.category_id "
            + "LEFT JOIN PURCHASE p ON p.wish_id = w.wish_id "
            + "WHERE w.wish_id = ?";

    private static final String SELECT_CONTRIBUTOR_NAMES
            = "SELECT DISTINCT u.name "
            + "FROM CONTRIBUTION co "
            + "JOIN USERS u ON co.contributor_id = u.user_id "
            + "WHERE co.wish_id = ? "
            + "ORDER BY u.name";

    public List<Integer> getAllWishIds() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL_IDS);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("wish_id"));
            }
        }
        return ids;
    }

    public Optional<WishCardData> findWishCardById(int wishId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_WISH_CARD)) {
            ps.setInt(1, wishId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapWishCard(con, rs));
            }
        }
    }

    private WishCardData mapWishCard(Connection con, ResultSet rs) throws SQLException {
        WishCardData card = new WishCardData();
        card.setWishId(rs.getInt("wish_id"));
        card.setStatus(rs.getString("status"));
        card.setItemName(rs.getString("item_name"));
        card.setPrice(rs.getBigDecimal("price"));
        card.setDescription(rs.getString("description"));
        card.setImageUrl(rs.getString("image_url"));
        card.setCategoryName(rs.getString("category_name"));

        boolean revealed = rs.getObject("purchase_wish_id") != null;
        card.setRevealed(revealed);
        if (revealed) {
            card.setGiftedBy(String.join(" & ", getContributorNames(con, card.getWishId())));
        }
        return card;
    }

    private List<String> getContributorNames(Connection con, int wishId) throws SQLException {
        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SELECT_CONTRIBUTOR_NAMES)) {
            ps.setInt(1, wishId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
            }
        }
        return names;
    }
    
}
