/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

/**
 *
 * @author Abo Alkhair
 */
public class WishList {
    private int wishListId;
    private String name;
    private String description;
    private int userId;

    public WishList() {
    }

    public WishList(int wishListId, String name, String description, int userId) {
        this.wishListId = wishListId;
        this.name = name;
        this.description = description;
        this.userId = userId;
    }

    public int getWishListId() {
        return wishListId;
    }

    public void setWishListId(int wishListId) {
        this.wishListId = wishListId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
}
