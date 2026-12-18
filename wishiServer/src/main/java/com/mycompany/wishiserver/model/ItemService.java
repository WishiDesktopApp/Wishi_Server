/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import com.mycompany.wishiserver.dao.CategoryDAO;
import com.mycompany.wishiserver.dao.ItemDAO;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * @author mohme
 */
public class ItemService {
    
        private static ExecutorService DB_EXECUTOR = 
             Executors.newSingleThreadExecutor(runnable -> {
                 Thread thread = new Thread(runnable, "catalog-db-thread");
                 thread.setDaemon(true);
                 return thread;
                 
                 
            });
     
        private  ItemDAO itemDAO = new ItemDAO();
        private  CategoryDAO categoryDAO = new CategoryDAO();
     
        public ItemListData loadCatalog() throws SQLException {
         
         Map<Integer, String> categoryNames = new HashMap<>();
        for (Category category : categoryDAO.getAllCategories()) {
            categoryNames.put(category.getCategoryId(), category.getName());
        }
     
          return new ItemListData(itemDAO.getAllItems(), categoryNames);
       }
     
        public CompletableFuture<ItemListData> loadCatalogAsync() {
         
            return CompletableFuture.supplyAsync(() -> {
                try{
                  return loadCatalog();
               }
                catch (SQLException ex) {
                 throw new CompletionException(ex);
               }
            }, DB_EXECUTOR);
        }
          
          
}
