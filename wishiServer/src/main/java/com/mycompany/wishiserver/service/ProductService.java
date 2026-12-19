package com.mycompany.wishiserver.service;

import java.sql.SQLException;

import com.mycompany.wishiserver.dao.ItemDAO;
import com.mycompany.wishiserver.model.Item;

public class ProductService {
    private ItemDAO itemDAO = new ItemDAO();

    public boolean insertProduct(Item item) {
        try {
            itemDAO.insertItem(item);
            return true;
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return false;
        }
    }
}
