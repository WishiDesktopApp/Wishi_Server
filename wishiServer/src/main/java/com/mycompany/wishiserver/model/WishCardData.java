/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.math.BigDecimal;

/**
 *
 * @author mohme
 */
public class WishCardData {

    private int wishId;
    private String itemName;
    private BigDecimal price;
    private String description;
    private byte[] imageData;
    private String categoryName;
    private String status;
    private boolean revealed;   // true when the gift was revealed
    private String giftedBy;    // used only when revealed (for example "Omar Tarek & Salma Hassan")
    private boolean contributed;

    public WishCardData(int wishId, String itemName, BigDecimal price, String description,
            byte[] imageData, String categoryName, String status, boolean revealed, String giftedBy) {
        this.wishId = wishId;
        this.itemName = itemName;
        this.price = price;
        this.description = description;
        this.imageData = imageData;
        this.categoryName = categoryName;
        this.status = status;
        this.revealed = revealed;
        this.giftedBy = giftedBy;
    }
    
    public WishCardData(){}

    public int getWishId() {
        return wishId;
    }

    public void setWishId(int wishId) {
        this.wishId = wishId;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setGiftedBy(String giftedBy) {
        this.giftedBy = giftedBy;
    }

    public String getGiftedBy() {
        return giftedBy;
    }
    
    public boolean isContributed() {
        return contributed;
    }

    public void setContributed(boolean contributed) {
        this.contributed = contributed;
    }

}
