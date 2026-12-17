package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.model.Server;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;


public class ProductCategory {
    
    @FXML
    private Button navProductCategoryButton;
    @FXML
    private Button navClientsButton;
    @FXML
    private Label daemonStatusLabel;
    @FXML
    private Label endpointLabel;
    @FXML
    private Label threadPoolLabel;
    @FXML
    private Label headerServerStatusLabel;
    @FXML
    private Label headerEndpointLabel;
    @FXML
    private Button stopServerGracefullyButton;
    @FXML
    private Label catalogProductsCountLabel;
    @FXML
    private Label averageCatalogPriceLabel;
    @FXML
    private Label priceSnapshotPolicyLabel;
    @FXML
    private TextField productNameField;
    @FXML
    private TextField productPriceField;
    @FXML
    private ComboBox<?> productCategoryComboBox;
    @FXML
    private TextArea productDescriptionArea;
    @FXML
    private Button insertProductButton;
    @FXML
    private Label CategoryInventoryTitleLabel;
    @FXML
    private TextField filterCatalogField;
    @FXML
    private ComboBox<?> filterCategoryComboBox;
    @FXML
    private TableView<?> catalogTableView;
    @FXML
    private TableColumn<?, ?> itemIdColumn;
    @FXML
    private TableColumn<?, ?> itemNameColumn;
    @FXML
    private TableColumn<?, ?> itemCategoryColumn;
    @FXML
    private TableColumn<?, ?> itemPriceColumn;
    @FXML
    private TableColumn<?, ?> itemActionsColumn;

    @FXML
    private void initialize() {
        Platform.runLater(() -> navProductCategoryButton.requestFocus());
        updateServerUI();
    }

    private void updateServerUI() {
        ClientsStatus.updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel, stopServerGracefullyButton);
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
        Server.toggleServer();
        updateServerUI();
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