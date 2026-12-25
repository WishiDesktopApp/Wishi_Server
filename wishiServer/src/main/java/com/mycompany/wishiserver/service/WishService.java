/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.WishDAO;
import com.mycompany.wishiserver.dao.FriendshipDAO;
import com.mycompany.wishiserver.model.WishCardData;
import java.sql.SQLException;
import java.util.List;


/**
 *
 * @author mohme
 */
public class WishService {
    
    private final WishDAO wishDAO = new WishDAO();
    private final FriendshipDAO friendshipDAO = new FriendshipDAO();
   
    public List<WishCardData> getWishesForUser(int userId) throws SQLException {
        return wishDAO.getWishesByUserId(userId);
    }
    
    public boolean addWish(int userId, int itemId) throws SQLException {
        return wishDAO.addWishForUser(userId, itemId);
    }

    public List<WishCardData> getWishesForFriend(int userId, int friendId) throws SQLException {
        if (friendId == userId || !friendshipDAO.areFriends(userId, friendId)) {
            return null;
        }
        return wishDAO.getWishesByUserId(friendId);
    }
    
     public boolean removeWish(int userId, int wishId) throws SQLException {
        return wishDAO.removeWish(userId, wishId);
    }
    
}
