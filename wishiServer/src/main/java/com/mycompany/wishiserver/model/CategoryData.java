/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.util.List;

/**
 *
 * @author mohme
 */
public class CategoryData {
    
    private List<Item> items;
    private List<Category> categories;

    public CategoryData() {
    }

    public CategoryData(List<Item> items, List<Category> categories) {
        this.items = items;
        this.categories = categories;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }
    
}
