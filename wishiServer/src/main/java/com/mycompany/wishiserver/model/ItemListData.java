/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.util.List;
import java.util.Map;

/**
 *
 * @author mohme
 */
public class ItemListData {
    
    private  List<Item> items;
    private  Map<Integer, String> categoryNames;
    
    
    public ItemListData(List<Item> items, Map<Integer, String> categoryNames ){
        this.items = items;
        this.categoryNames = categoryNames;
    
    }
    
    public List<Item> getItems() {
        return items;
    }

    public Map<Integer, String> getCategoryNames() {
        return categoryNames;
    }
    
}
