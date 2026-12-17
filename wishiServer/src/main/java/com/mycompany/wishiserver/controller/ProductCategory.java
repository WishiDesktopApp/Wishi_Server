package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class ProductCategory {
    
    @FXML
    private Button navProductCategoryButton;

    @FXML
    private void initialize() {
     Platform.runLater(() -> navProductCategoryButton.requestFocus());
    }

  
    @FXML
    private void handleShowClients(ActionEvent event) {
        try {
            App.setRoot("clients-status");
        } catch (IOException ex) {
           DialogUtils.showError("Error", "Couldn't open clients status screen", ex);
        }
    }

    @FXML
    private void handleShowProductCategory(ActionEvent event) {
        try {
            App.setRoot("product-category");
        } catch (IOException ex) {
            DialogUtils.showError("Error", "Couldn't open product category screen", ex);
        }
    }

    @FXML
    private void handleStopServerGracefully(ActionEvent event) {
        // TODO
    }

    @FXML
    private void handleInsertProduct(ActionEvent event) {
        // TODO
    }

    @FXML
    private void handleFilterCategory(ActionEvent event) {
        // TODO
    }

}