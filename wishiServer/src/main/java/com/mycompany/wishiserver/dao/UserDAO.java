/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.User;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mohme
 */
public class UserDAO {
    
    private static final String SELECT_ALL
            = "SELECT user_id, name, birth_date, status FROM USERS ORDER BY user_id";
    private static final String LOGIN_QUERY
            = "SELECT user_id, name, birth_date, status FROM USERS WHERE name = ? AND password = ?";
    private static final String CHECK_USERNAME_QUERY
            = "SELECT 1 FROM USERS WHERE LOWER(name) = LOWER(?)";
    private static final String CHECK_USERNAME_EXCLUDING_SELF_QUERY
            = "SELECT 1 FROM USERS WHERE LOWER(name) = LOWER(?) AND user_id <> ?";
    private static final String INSERT_USER_QUERY
            = "INSERT INTO USERS (name, password, birth_date, status) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_PROFILE_QUERY
            = "UPDATE USERS SET name = ?, birth_date = ? WHERE user_id = ?";
    private static final String SELECT_USER_BY_ID
            = "SELECT user_id, name, birth_date, status FROM USERS WHERE user_id = ?";
    private static final String INSERT_WISH_LIST_QUERY
            = "INSERT INTO WISH_LIST (name, description, user_id) VALUES (?, ?, ?)";
    private static final String UPDATE_STATUS_QUERY
            = "UPDATE USERS SET status = ? WHERE user_id = ?";
    private static final String UPDATE_ALL_OFFLINE_QUERY
            = "UPDATE USERS SET status = ? WHERE status <> ?";
    
    private static final String USER_WISH_LIST_IDS
            = "(SELECT wish_list_id FROM WISH_LIST WHERE user_id = ?)";
    private static final String USER_WISH_IDS
            = "(SELECT wish_id FROM WISH WHERE wish_list_id IN " + USER_WISH_LIST_IDS + ")";
    private static final String USER_ROOM_IDS
            = "(SELECT room_id FROM CHAT_ROOM WHERE wish_id IN " + USER_WISH_IDS + ")";
    
    private static final String[] DELETE_RELATED_DATA = {
        "DELETE FROM MESSAGE WHERE room_id IN " + USER_ROOM_IDS,
        "DELETE FROM MESSAGE WHERE sender_id = ?",
        "DELETE FROM CHAT_PARTICIPANT WHERE room_id IN " + USER_ROOM_IDS,
        "DELETE FROM CHAT_PARTICIPANT WHERE user_id = ?",
        "DELETE FROM CHAT_ROOM WHERE wish_id IN " + USER_WISH_IDS,
        "DELETE FROM NOTIFICATION WHERE wish_id IN " + USER_WISH_IDS,
        "DELETE FROM NOTIFICATION WHERE user_id = ?",
        "DELETE FROM CONTRIBUTION WHERE wish_id IN " + USER_WISH_IDS,
        "DELETE FROM CONTRIBUTION WHERE contributor_id = ?",
        "DELETE FROM PURCHASE WHERE wish_id IN " + USER_WISH_IDS,
        "DELETE FROM WISH WHERE wish_list_id IN " + USER_WISH_LIST_IDS,
        "DELETE FROM WISH_LIST WHERE user_id = ?",
        "DELETE FROM FRIENDSHIP WHERE requester_id = ? OR receiver_id = ?"
    };
    
      private static final String DELETE_USER = "DELETE FROM USERS WHERE user_id = ?";

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }
        return users;
    }

    public User login(String name, String password) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(LOGIN_QUERY)) {
            ps.setString(1, name);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    ServerLogger.log("DB", "Failed login attempt for user: " + name);
                    return null;
                }
                User user = mapUser(rs);
                updateUserStatus(con, user.getUserId(), User.STATUS_ONLINE);
                user.setStatus(User.STATUS_ONLINE);
                ServerLogger.log("DB", "User logged in: " + user.getName() + " (id=" + user.getUserId() + ")");
                return user;
            }
        }
    }

    public User register(User newUser) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (usernameExists(con, newUser.getName())) {
                    con.rollback();
                    ServerLogger.log("DB", "Registration rejected (duplicate username): " + newUser.getName());
                    return null;
                }

                int userId;
                try (PreparedStatement ps = con.prepareStatement(INSERT_USER_QUERY, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, newUser.getName());
                    ps.setString(2, newUser.getPassword());
                    if (newUser.getBirthDate() != null) {
                        ps.setDate(3, Date.valueOf(newUser.getBirthDate()));
                    } else {
                        ps.setNull(3, Types.DATE);
                    }
                    ps.setInt(4, User.STATUS_ONLINE);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated user_id.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(INSERT_WISH_LIST_QUERY)) {
                    ps.setString(1, newUser.getName() + "'s Wish List");
                    ps.setString(2, "Personal wish list");
                    ps.setInt(3, userId);
                    ps.executeUpdate();
                }

                con.commit();
                ServerLogger.log("DB", "Registered user: " + newUser.getName() + " (id=" + userId + ")");
                return new User(userId, newUser.getName(), null, newUser.getBirthDate(), User.STATUS_ONLINE);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private boolean usernameExists(Connection con, String name) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(CHECK_USERNAME_QUERY)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean usernameExistsForOtherUser(Connection con, String name, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(CHECK_USERNAME_EXCLUDING_SELF_QUERY)) {
            ps.setString(1, name);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public User updateProfile(int userId, String name, LocalDate birthDate) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (usernameExistsForOtherUser(con, name, userId)) {
                    con.rollback();
                    ServerLogger.log("DB", "Profile update rejected (duplicate username): " + name);
                    return null;
                }

                try (PreparedStatement ps = con.prepareStatement(UPDATE_PROFILE_QUERY)) {
                    ps.setString(1, name);
                    if (birthDate != null) {
                        ps.setDate(2, Date.valueOf(birthDate));
                    } else {
                        ps.setNull(2, Types.DATE);
                    }
                    ps.setInt(3, userId);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("User not found for profile update.");
                    }
                }

                User updatedUser = findUserById(con, userId);
                con.commit();
                ServerLogger.log("DB", "User #" + userId + " updated profile (name=" + name + ")");
                return updatedUser;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private User findUserById(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_USER_BY_ID)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("User not found: #" + userId);
                }
                return mapUser(rs);
            }
        }
    }

    public void updateUserStatus(int userId, int status) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            updateUserStatus(con, userId, status);
        }
    }

    public void setAllOffline() throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_ALL_OFFLINE_QUERY)) {
            ps.setInt(1, User.STATUS_OFFLINE);
            ps.setInt(2, User.STATUS_OFFLINE);
            ps.executeUpdate();
        }
    }

    private void updateUserStatus(Connection con, int userId, int status) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(UPDATE_STATUS_QUERY)) {
            ps.setInt(1, status);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));

        Date birthDate = rs.getDate("birth_date");
        if (birthDate != null) {
            user.setBirthDate(birthDate.toLocalDate());
        }

        user.setStatus(rs.getInt("status"));
        return user;
    }
    
     
    public boolean deleteUser(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (String sql : DELETE_RELATED_DATA) {
                    executeUpdate(con, sql, userId);
                }
                int deletedUsers = executeUpdate(con, DELETE_USER, userId);
                con.commit();
                return deletedUsers > 0;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // Runs one statement; every "?" in it receives the user id
    private int executeUpdate(Connection con, String sql, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int parameters = ps.getParameterMetaData().getParameterCount();
            for (int i = 1; i <= parameters; i++) {
                ps.setInt(i, userId);
            }
            return ps.executeUpdate();
        }
    }
    
    
    
}
