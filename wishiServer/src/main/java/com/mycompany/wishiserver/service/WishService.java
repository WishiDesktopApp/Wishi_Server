/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.WishDAO;
import com.mycompany.wishiserver.model.WishCardData;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 *
 * @author mohme
 */
public class WishService {
    
    private final WishDAO wishDAO = new WishDAO();
    private final Random random = new Random();

    /**
     * Picks one wish at random from all the wishes in the DB.
     */
    public Optional<WishCardData> getRandomWish() throws SQLException {
        List<Integer> wishIds = wishDAO.getAllWishIds();
        if (wishIds.isEmpty()) {
            return Optional.empty();
        }
        int randomWishId = wishIds.get(random.nextInt(wishIds.size()));
        return wishDAO.findWishCardById(randomWishId);
    }
    
}
