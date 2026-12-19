/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author mohme
 */
public class ItemListData {
    
    private  List<Item> items;
    private  List<Category> categories;
    private  Map<Integer, String> categoryNames = new HashMap<>();
    
    
    public ItemListData(List<Item> items, List<Category> categories){
        this.items = items;
        this.categories = categories;
        for (Category category : categories) {
            categoryNames.put(category.getCategoryId(), category.getName());
        }
    
    }
    
    public List<Item> getItems() {
        return items;
    }

    public Map<Integer, String> getCategoryNames() {
        return categoryNames;
    }
    
    public List<Category> getCategories() {
        return categories;
    }
    
}
