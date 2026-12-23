package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.Utils.ServerLogger;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mycompany.wishiserver.dao.CategoryDAO;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.CategoryData;

public class CategoryService {

    private CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getAllCategories() {
        try {
            return categoryDAO.getAllCategories();
        } catch (SQLException e) {
            ServerLogger.log("ERROR", "Failed to load categories: " + e.getMessage());
            throw new RuntimeException("Failed to load categories", e);
        }
    }

    public boolean addCategory(Category category) {
        try {
            return categoryDAO.addCategory(category);
        } catch (SQLException e) {
            ServerLogger.log("ERROR", "Failed to add category '" + category.getName() + "': " + e.getMessage());
            throw new RuntimeException("Failed to add category", e);
        }
    }

    public CategoryData getCatalog() throws SQLException {
        return new CategoryData(categoryDAO.getAllItems(), getAllCategories());
    }
    
    public CategoryData getCatalogForUser(int userId) throws SQLException {
        return new CategoryData(categoryDAO.getAvailableItemsForUser(userId), getAllCategories());
    }
}
