
package com.mycompany.wishiserver.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.mycompany.wishiserver.dao.ItemDAO;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.ItemListData;

public class ProductService {

    private final ItemDAO itemDAO = new ItemDAO();
    private final CategoryService categoryService = new CategoryService();

    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "catalog-db-thread");
        thread.setDaemon(true);
        return thread;
    });

    public boolean insertProduct(Item item) {
        try {
            itemDAO.insertItem(item);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ItemListData loadCatalog() throws SQLException {
        Map<Integer, String> categoryNames = new HashMap<>();
        List<Category> categories = categoryService.getAllCategories();
        for (Category category : categories) {
            categoryNames.put(
                    category.getCategoryId(),
                    category.getName());
        }

        return new ItemListData(
                itemDAO.getAllItems(),
                categoryNames);
    }

    public CompletableFuture<ItemListData> loadCatalogAsync() {

        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadCatalog();
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, DB_EXECUTOR);
    }
}
