/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.model.Item;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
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
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    } 
    
    public void setData(Item item, String categoryName) {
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
                if (!imageErrorShown) {
                imageErrorShown = true;
                Platform.runLater(() -> DialogUtils.showError(
                        "Image error",
                        "Some product images could not be displayed.",
                        new Exception("The image link of a product is not valid.")));
             }
            }
        }
    }

    public void setDetailsVisible(boolean visible) {
        itemDetailsBox.setVisible(visible);
        itemDetailsBox.setManaged(visible);
    }
    
}
