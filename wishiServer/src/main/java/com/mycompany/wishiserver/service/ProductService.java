
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.Utils.ServerLogger;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.mycompany.wishiserver.dao.ItemDAO;
import com.mycompany.wishiserver.dao.CategoryDAO;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.ItemListData;

public class ProductService {
    private  CategoryDAO categoryDAO = new CategoryDAO();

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
            ServerLogger.log("ERROR", "Failed to insert item '" + item.getName() + "': " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public ItemListData loadCatalog() throws SQLException {
         
            List<Category> categories = categoryDAO.getAllCategories();
            List<Item> items = itemDAO.getAllItems();
     
          return new ItemListData(items, categories);
       }

    public CompletableFuture<ItemListData> loadCatalogAsync() {

        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadCatalog();
            } catch (Exception e) {
                ServerLogger.log("ERROR", "Failed to load catalog: " + e.getMessage());
                throw new CompletionException(e);
            }
        }, DB_EXECUTOR);
    }
}
