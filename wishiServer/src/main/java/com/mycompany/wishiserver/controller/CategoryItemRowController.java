/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.Utils.DialogUtils;
import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.dao.ItemDAO;
import com.mycompany.wishiserver.model.Item;
import java.net.URL;
import java.sql.SQLException;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

/**
 * FXML Controller class
 *
 * @author mohme
 */
public class CategoryItemRowController implements Initializable {

    @FXML
    private Label itemNameLabel;
    @FXML
    private ImageView itemIconView;
    @FXML
    private HBox itemDetailsBox;
    @FXML
    private Label itemCategoryLabel;
    @FXML
    private Label itemIdLabel;
    @FXML
    private Label itemPriceLabel;
    @FXML
    private Button editItemButton;
    @FXML
    private Button deleteItemButton;

    private boolean imageErrorShown = false;
    private Item currentItem;
    private Map<Integer, String> categoryNames;
    private Runnable onItemUpdated;
    private final ItemDAO itemDAO = new ItemDAO();
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    } 
    
    public void setData(Item item, Map<Integer, String> categoryNames, Runnable onItemUpdated) {
        this.currentItem = item;
        this.categoryNames = categoryNames;
        this.onItemUpdated = onItemUpdated;

        String categoryName = categoryNames != null
                ? categoryNames.getOrDefault(item.getCategoryId(), "")
                : "";
        itemNameLabel.setText(item.getName());
        itemCategoryLabel.setText(categoryName);
        itemIdLabel.setText("ID #" + item.getItemId());
        itemPriceLabel.setText(item.getPrice() + " EGP");

        itemIconView.setImage(null);
        String url = item.getImageUrl();
        if (url != null && !url.isBlank()) {
            try {
                itemIconView.setImage(new Image(url, true));
            } catch (IllegalArgumentException ex) {
                // if (!imageErrorShown) {
                // imageErrorShown = true;
                // Platform.runLater(() -> DialogUtils.showError(
                // "Image error",
                // "Some product images could not be displayed.",
                //         new Exception("The image link of a product is not valid.")));
             //}
            }
        }
    }

    public void setDetailsVisible(boolean visible) {
        itemDetailsBox.setVisible(visible);
        itemDetailsBox.setManaged(visible);
    }

    @FXML
    private void editItemAction(ActionEvent event) {
        if (currentItem == null) {
            return;
        }

        Item updatedItem = DialogUtils.showEditItemDialog(currentItem, categoryNames);
        if (updatedItem == null) {
            return;
        }

        try {
            boolean updated = itemDAO.updateItem(updatedItem);
            if (!updated) {
                DialogUtils.showError("Update Failed", "Item could not be updated.", new Exception("No matching item found in the database."));
                return;
            }
            setData(updatedItem, categoryNames, onItemUpdated);
            if (onItemUpdated != null) {
                onItemUpdated.run(); // to refresh the list in the parent controller
            }
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to update item #" + updatedItem.getItemId() + ": " + ex.getMessage());
            DialogUtils.showError("Database Error", "Couldn't update item in the database.", ex);
        }
    }

    @FXML
    private void deleteItemAction(ActionEvent event) {
        if (currentItem == null) {
            return;
        }

        boolean confirmed = DialogUtils.showConfirmDelete();
        if (!confirmed) {
            return;
        }

        try {
            boolean deleted = itemDAO.deleteItem(currentItem.getItemId());
            if (!deleted) {
                DialogUtils.showError("Delete Failed", "Item could not be deleted.",
                        new Exception("No matching item found in the database."));
                return;
            }
            if (onItemUpdated != null) {
                onItemUpdated.run(); // to refresh the list in the parent controller
            }
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to delete item #" + currentItem.getItemId() + ": " + ex.getMessage());
            DialogUtils.showError("Database Error", "Couldn't delete item from the database.", ex);
        }
    }
    
}
