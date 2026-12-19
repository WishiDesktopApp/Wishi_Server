package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.dao.CategoryDAO;
import com.mycompany.wishiserver.dao.ItemDAO;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.ItemListData;
import com.mycompany.wishiserver.model.ItemService;
import com.mycompany.wishiserver.model.Server;
import com.mycompany.wishiserver.service.CategoryService;
import com.mycompany.wishiserver.service.ProductService;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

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
    private ComboBox<Category> productCategoryComboBox;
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
    private ListView<Item> catalogListView;

    @FXML
    private ImageView productImageView;

    @FXML
    private Label imageNameLabel;

    private File selectedImage;

    private ItemService itemService = new ItemService();

    @FXML
    private void initialize() {
        Platform.runLater(() -> navProductCategoryButton.requestFocus());
        updateServerUI();
        loadItems();
        loadCategories();
    }

    private void loadCategories() {

        try {

            CategoryService categoryService = new CategoryService();

            ObservableList<Category> categories = FXCollections.observableArrayList(
                    categoryService.getAllCategories());

            productCategoryComboBox.setItems(categories);

        } catch (RuntimeException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Categories Loading Failed");
            alert.setContentText("Could not load categories. Please try again.");
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    private void updateServerUI() {
        ClientsStatus.updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel,
                stopServerGracefullyButton);
    }

    private void loadItems() {

        itemService.loadCatalogAsync()
                .thenAccept(data -> Platform.runLater(() -> showItems(data)))
                .exceptionally(ex -> {

                    Platform.runLater(() -> DialogUtils.showError(
                            "Couldn't load products",
                            "Products could not be loaded.",
                            new Exception("Please check that the database server is running and try again.")));
                    return null;
                });

    }

    private void showItems(ItemListData data) {
        List<Item> items = data.getItems();

        // The row layout comes from category-item-row xml file, nothing is built here
        catalogListView.setCellFactory(lv -> new ItemListCell(data.getCategoryNames()));
        catalogListView.setItems(FXCollections.observableArrayList(items));

        // Replace the hardcoded numbers with the real ones
        int total = 0;
        for (Item item : items) {
            if (item.getPrice() != null) {
                total += item.getPrice().intValue();
            }
        }
        int count = items.size();
        CategoryInventoryTitleLabel.setText("Category Inventory (" + count + ")");
        catalogProductsCountLabel.setText(String.valueOf(count));
        averageCatalogPriceLabel.setText(String.valueOf(count == 0 ? 0 : total / count));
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
    private void handleInsertProduct() {

        try {
            String name = productNameField.getText();
            String description = productDescriptionArea.getText();

            BigDecimal price = new BigDecimal(
                    productPriceField.getText());

            Category selectedCategory = productCategoryComboBox.getValue();

            if (selectedCategory == null) {
                throw new IllegalArgumentException("Please select a category");
            }

            if (selectedImage == null) {
                throw new IllegalArgumentException("Please select an image");
            }

            Item newItem = new Item(
                    name,
                    price,
                    description,
                    selectedImage.getName(),
                    selectedCategory.getCategoryId());

            boolean success = new ProductService().insertProduct(newItem);

            if (success) {
                showAlert("Success", "Product added successfully!");
                clearFields();
                loadItems();
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid price.");

        } catch (IllegalArgumentException e) {
            showAlert("Error", e.getMessage());

        } catch (RuntimeException e) {
            showAlert("Error", "Failed to insert product.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFilterCategory(ActionEvent event) {
        // TODO
    }

    @FXML
    private void handleChooseImage() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Choose Product Image");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg"));

        File file = fileChooser.showOpenDialog(
                productImageView.getScene().getWindow());

        if (file != null) {

            selectedImage = file;

            Image image = new Image(file.toURI().toString());

            productImageView.setImage(image);

            imageNameLabel.setText(file.getName());
        }
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void clearFields() {

        productNameField.clear();
        productPriceField.clear();
        productDescriptionArea.clear();
        productCategoryComboBox.getSelectionModel().clearSelection();
        selectedImage = null;
        productImageView.setImage(null);
        imageNameLabel.setText("No image selected");
    }
}
