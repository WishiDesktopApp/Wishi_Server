/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.math.BigDecimal;

/**
 *
 * @author Abo Alkhair
 */
public class Item {
    private int itemId;
    private String name;
    private BigDecimal price;
    private String description;
    private byte[] imageData;
    private int categoryId;

    public Item() {
    }

    public Item(int itemId, String name, BigDecimal price, String description, byte[] imageData, int categoryId) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageData = imageData;
        this.categoryId = categoryId;
    }

    public Item(String name, BigDecimal price, String description, byte[] imageData, int categoryId) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageData = imageData;
        this.categoryId = categoryId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

}
