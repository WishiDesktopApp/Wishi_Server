/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.util.Locale;

/**
 *
 * @author mohme
 */
public class ItemFilter {
    
     public static final int ALL_CATEGORIES_ID = 0;

    private final int categoryId;
    private final String namePrefix;

    public ItemFilter(int categoryId, String searchText) {
        this.categoryId = categoryId;
        this.namePrefix = normalize(searchText);
    }

    public boolean matches(Item item) {
        return matchesCategory(item) && matchesName(item);
    }

    private boolean matchesCategory(Item item) {
        return categoryId == ALL_CATEGORIES_ID || item.getCategoryId() == categoryId;
    }

    private boolean matchesName(Item item) {
        return normalize(item.getName()).startsWith(namePrefix);
    }

    private static String normalize(String text) {
        return text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
    }
    
}
