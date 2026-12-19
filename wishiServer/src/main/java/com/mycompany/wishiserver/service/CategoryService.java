package com.mycompany.wishiserver.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mycompany.wishiserver.dao.CategoryDAO;
import com.mycompany.wishiserver.model.Category;

public class CategoryService {
    private CategoryDAO categoryDAO=new CategoryDAO();

    public  List<Category>getAllCategories() {
        try {
            return categoryDAO.getAllCategories();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load categories", e);
        }
    }

    public boolean addCategory(Category category) {
        try {
            return categoryDAO.addCategory(category);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add category", e);
        }
    }
}
