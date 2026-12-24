/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.WishCardData;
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
public class WishDAO {

    private static final String SELECT_ALL_IDS
            = "SELECT wish_id FROM WISH ORDER BY wish_id";
//
//    // A wish + its item + the item's category. PURCHASE exists only for a revealed gift.
//    private static final String SELECT_WISH_CARD
//            = "SELECT w.wish_id, w.status, i.name AS item_name, i.price, i.description, "
//            + "i.image_data, c.name AS category_name, p.wish_id AS purchase_wish_id "
//            + "FROM WISH w "
//            + "JOIN ITEM i ON w.item_id = i.item_id "
//            + "JOIN CATEGORY c ON i.category_id = c.category_id "
//            + "LEFT JOIN PURCHASE p ON p.wish_id = w.wish_id "
//            + "WHERE w.wish_id = ?";
//
//    private static final String SELECT_CONTRIBUTOR_NAMES
//            = "SELECT DISTINCT u.name "
//            + "FROM CONTRIBUTION co "
//            + "JOIN USERS u ON co.contributor_id = u.user_id "
//            + "WHERE co.wish_id = ? "
//            + "ORDER BY u.name";
//
//    private static final String SELECT_WISH_LIST_ID_BY_USER
//            = "SELECT wish_list_id FROM WISH_LIST WHERE user_id = ?";
//
//    private static final String CHECK_WISH_EXISTS
//            = "SELECT 1 FROM WISH WHERE wish_list_id = ? AND item_id = ?";
//
//    private static final String INSERT_WISH
//            = "INSERT INTO WISH (status, wish_list_id, item_id) VALUES (?, ?, ?)";
//
//    private static final String STATUS_OPEN = "OPEN";
//
//    private static final String SELECT_WISHES_BY_USER
//            = "SELECT w.wish_id, w.status, i.name AS item_name, i.price, i.description, "
//            + "i.image_data, c.name AS category_name, p.wish_id AS purchase_wish_id "
//            + "FROM WISH w "
//            + "JOIN WISH_LIST wl ON w.wish_list_id = wl.wish_list_id "
//            + "JOIN ITEM i ON w.item_id = i.item_id "
//            + "JOIN CATEGORY c ON i.category_id = c.category_id "
//            + "LEFT JOIN PURCHASE p ON p.wish_id = w.wish_id "
//            + "WHERE wl.user_id = ? "
//            + "ORDER BY w.added_at DESC, w.wish_id DESC";
//
//    private static final String UNLINK_NOTIFICATIONS
//            = "UPDATE NOTIFICATION SET wish_id = NULL WHERE wish_id = ?";
//
//    private static final String DELETE_CHAT_MESSAGES
//            = "DELETE FROM MESSAGE WHERE room_id IN (SELECT room_id FROM CHAT_ROOM WHERE wish_id = ?)";
//
//    private static final String DELETE_CHAT_PARTICIPANTS
//            = "DELETE FROM CHAT_PARTICIPANT WHERE room_id IN (SELECT room_id FROM CHAT_ROOM WHERE wish_id = ?)";
//
//    private static final String DELETE_CHAT_ROOM
//            = "DELETE FROM CHAT_ROOM WHERE wish_id = ?";
//    
//     private static final String DELETE_REMOVABLE_WISH
//            = "DELETE FROM WISH WHERE wish_id = ? "
//            + "AND wish_list_id IN (SELECT wish_list_id FROM WISH_LIST WHERE user_id = ?) "
//            + "AND NOT EXISTS (SELECT 1 FROM CONTRIBUTION co WHERE co.wish_id = WISH.wish_id) "
//            + "AND NOT EXISTS (SELECT 1 FROM PURCHASE p WHERE p.wish_id = WISH.wish_id)";
    
    private static final String SELECT_CONTRIBUTOR_NAMES
            = "SELECT DISTINCT u.name "
            + "FROM CONTRIBUTION co "
            + "JOIN USERS u ON co.contributor_id = u.user_id "
            + "WHERE co.wish_id = ? "
            + "ORDER BY u.name";
    
     private static final String SELECT_WISH_LIST_ID_BY_USER
            = "SELECT wish_list_id FROM WISH_LIST WHERE user_id = ?";

    private static final String CHECK_WISH_EXISTS
            = "SELECT 1 FROM WISH WHERE wish_list_id = ? AND item_id = ?";

    private static final String INSERT_WISH
            = "INSERT INTO WISH (status, wish_list_id, item_id) VALUES (?, ?, ?)";
    
    private static final String STATUS_OPEN = "OPEN";

    // Notifications are kept as history, they only lose the link to the wish
    private static final String UNLINK_NOTIFICATIONS
            = "UPDATE NOTIFICATION SET wish_id = NULL WHERE wish_id = ?";

    private static final String DELETE_CHAT_MESSAGES
            = "DELETE FROM MESSAGE WHERE room_id IN (SELECT room_id FROM CHAT_ROOM WHERE wish_id = ?)";

    private static final String DELETE_CHAT_PARTICIPANTS
            = "DELETE FROM CHAT_PARTICIPANT WHERE room_id IN (SELECT room_id FROM CHAT_ROOM WHERE wish_id = ?)";

    private static final String DELETE_CHAT_ROOM
            = "DELETE FROM CHAT_ROOM WHERE wish_id = ?";

    // Deletes only the user's own wish, and only if nobody contributed to it or bought it
    private static final String DELETE_REMOVABLE_WISH
            = "DELETE FROM WISH WHERE wish_id = ? "
            + "AND wish_list_id IN (SELECT wish_list_id FROM WISH_LIST WHERE user_id = ?) "
            + "AND NOT EXISTS (SELECT 1 FROM CONTRIBUTION co WHERE co.wish_id = WISH.wish_id) "
            + "AND NOT EXISTS (SELECT 1 FROM PURCHASE p WHERE p.wish_id = WISH.wish_id)";

    private static final String SELECT_WISHES_BY_USER
            = "SELECT w.wish_id, w.status, i.name AS item_name, i.price, i.description, "
            + "i.image_data, c.name AS category_name, p.wish_id AS purchase_wish_id "
            + "FROM WISH w "
            + "JOIN WISH_LIST wl ON w.wish_list_id = wl.wish_list_id "
            + "JOIN ITEM i ON w.item_id = i.item_id "
            + "JOIN CATEGORY c ON i.category_id = c.category_id "
            + "LEFT JOIN PURCHASE p ON p.wish_id = w.wish_id "
            + "WHERE wl.user_id = ? "
            + "ORDER BY w.added_at DESC, w.wish_id DESC";

//    public List<Integer> getAllWishIds() throws SQLException {
//        List<Integer> ids = new ArrayList<>();
//        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_ALL_IDS); ResultSet rs = ps.executeQuery()) {
//            while (rs.next()) {
//                ids.add(rs.getInt("wish_id"));
//            }
//        }
//        return ids;
//    }

//    public Optional<WishCardData> findWishCardById(int wishId) throws SQLException {
//        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_WISH_CARD)) {
//            ps.setInt(1, wishId);
//            try (ResultSet rs = ps.executeQuery()) {
//                if (!rs.next()) {
//                    return Optional.empty();
//                }
//                return Optional.of(mapWishCard(con, rs));
//            }
//        }
//    }

    private WishCardData mapWishCard(Connection con, ResultSet rs) throws SQLException {
        WishCardData card = new WishCardData();
        card.setWishId(rs.getInt("wish_id"));
        card.setStatus(rs.getString("status"));
        card.setItemName(rs.getString("item_name"));
        card.setPrice(rs.getBigDecimal("price"));
        card.setDescription(rs.getString("description"));
        card.setImageData(rs.getBytes("image_data"));
        card.setCategoryName(rs.getString("category_name"));
        
        List<String> contributors = getContributorNames(con, card.getWishId());
        card.setContributed(!contributors.isEmpty());

        boolean revealed = rs.getObject("purchase_wish_id") != null;
        card.setRevealed(revealed);
        if (revealed) {
           card.setGiftedBy(String.join(" & ", contributors));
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

    public List<WishCardData> getWishesByUserId(int userId) throws SQLException {
        List<WishCardData> wishes = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_WISHES_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    wishes.add(mapWishCard(con, rs));
                }
            }
        }
        return wishes;
    }

    public boolean addWishForUser(int userId, int itemId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            Integer wishListId = findWishListId(con, userId);
            if (wishListId == null) {
                throw new SQLException("No wish list found for user #" + userId);
            }
            if (wishExists(con, wishListId, itemId)) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(INSERT_WISH)) {
                ps.setString(1, STATUS_OPEN);
                ps.setInt(2, wishListId);
                ps.setInt(3, itemId);
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    ServerLogger.log("DB", "User #" + userId + " added item #" + itemId + " to wish list #" + wishListId);
                }
                return rowsAffected > 0;
            }
        }
    }

    private Integer findWishListId(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_WISH_LIST_ID_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("wish_list_id") : null;
            }
        }
    }

    private boolean wishExists(Connection con, int wishListId, int itemId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(CHECK_WISH_EXISTS)) {
            ps.setInt(1, wishListId);
            ps.setInt(2, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    public boolean removeWish(int userId, int wishId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                executeForWish(con, UNLINK_NOTIFICATIONS, wishId);
                executeForWish(con, DELETE_CHAT_MESSAGES, wishId);
                executeForWish(con, DELETE_CHAT_PARTICIPANTS, wishId);
                executeForWish(con, DELETE_CHAT_ROOM, wishId);
                if (!deleteRemovableWish(con, userId, wishId)) {
                    con.rollback(); // undoes the clean-up above
                    return false;
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
        ServerLogger.log("DB", "User #" + userId + " removed wish #" + wishId + " from the wish list.");
        return true;
    }

    private void executeForWish(Connection con, String sql, int wishId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            ps.executeUpdate();
        }
    }

    private boolean deleteRemovableWish(Connection con, int userId, int wishId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(DELETE_REMOVABLE_WISH)) {
            ps.setInt(1, wishId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

}
