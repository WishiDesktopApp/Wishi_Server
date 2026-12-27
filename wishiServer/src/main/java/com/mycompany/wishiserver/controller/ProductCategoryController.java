package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.Utils.DialogUtils;
import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.ItemFilter;
import com.mycompany.wishiserver.model.ItemListData;
import com.mycompany.wishiserver.network.Server;
import com.mycompany.wishiserver.service.CategoryService;
import com.mycompany.wishiserver.service.ProductService;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class ProductCategoryController {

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
    private TextField newCategoryNameField;
    @FXML
    private Button addCategoryButton;
    @FXML
    private Label CategoryInventoryTitleLabel;

    @FXML
    private ComboBox<Category> filterCategoryComboBox;

    @FXML
    private ListView<Item> catalogListView;

    private static final int ALL_CATEGORIES_ID = 0;
    private final ObservableList<Item> allItems = FXCollections.observableArrayList();
    private final FilteredList<Item> filteredItems = new FilteredList<>(allItems);

    @FXML
    private ImageView productImageView;

    @FXML
    private Label imageNameLabel;

    private File selectedImage;

    private ProductService productService = new ProductService();
    @FXML
    private Button chooseImageButton;
    @FXML
    private TextField searchIteamFiled;

    @FXML
    private void initialize() {
        navClientsButton.getStyleClass().remove("nav-button-active");
        navProductCategoryButton.getStyleClass().remove("nav-button-active");
        navProductCategoryButton.getStyleClass().add("nav-button-active");
        Platform.runLater(() -> navProductCategoryButton.requestFocus());
        Server.setOnStateChanged(this::updateServerUI);
        updateServerUI();
        setupListAndFilter();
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
            DialogUtils.showError("Database Error", "Could not load categories. Please try again.", e);

        }
    }

    private void updateServerUI() {
        ClientsStatusController.updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel,
                headerEndpointLabel, stopServerGracefullyButton);
    }

    private void loadItems() {

        productService.loadCatalogAsync()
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
        catalogListView.setCellFactory(lv -> new ItemListCell(data.getCategoryNames(), this::loadItems));

        allItems.setAll(items);

        fillCategoryFilter(data.getCategories());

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

    private void fillCategoryFilter(List<Category> categories) {

        List<Category> options = new ArrayList<>();
        options.add(new Category(ALL_CATEGORIES_ID, "All"));   // first option = no filtering
        options.addAll(categories);

        filterCategoryComboBox.setItems(FXCollections.observableArrayList(options));
        filterCategoryComboBox.getSelectionModel().selectFirst();
    }

    private void setupListAndFilter() {
        //The list always shows the filtered view of the items
        catalogListView.setItems(filteredItems);
        catalogListView.prefHeightProperty().bind(
        Bindings.size(filteredItems).multiply(54).add(10));

        //The combo box holds Category objects, so tell it to display their names
        filterCategoryComboBox.setConverter(new StringConverter<Category>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getName();
            }

            @Override
            public Category fromString(String text) {
                return null;
            }
        });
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
                    Files.readAllBytes(selectedImage.toPath()),
                    selectedCategory.getCategoryId());

            boolean success = productService.insertProduct(newItem);

            if (success) {
                DialogUtils.showInfo("Success", "Product inserted successfully.");
                clearFields();
                loadItems();
            } else {
                DialogUtils.showError(
                        "Insert Failed",
                        "Product could not be saved.",
                        new Exception("The database did not insert the product."));
            }

        } catch (NumberFormatException e) {
            DialogUtils.showError("Error", "Please enter a valid price.", e);

        } catch (IOException e) {
            DialogUtils.showError("Image Error", "Could not read the selected image.", e);

        } catch (IllegalArgumentException e) {
            DialogUtils.showError("Error", e.getMessage(), e);

        } catch (RuntimeException e) {
            DialogUtils.showError("Error", "Failed to insert product.", e);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFilterCategory() {
        applyFilter();
    }

    @FXML
    private void handleAddCategory(ActionEvent event) {
        String name = newCategoryNameField.getText() == null
                ? "" : newCategoryNameField.getText().trim();

        if (name.isEmpty()) {
            DialogUtils.showError(
                    "Invalid Input",
                    "Category name cannot be empty.",
                    new IllegalArgumentException("Please enter a category name."));
            return;
        }

        Category newCategory = new Category();
        newCategory.setName(name);

        try {
            boolean success = new CategoryService().addCategory(newCategory);
            if (!success) {
                DialogUtils.showError(
                        "Insert Failed",
                        "Category could not be added.",
                        new Exception("No rows were inserted."));
                return;
            }
            newCategoryNameField.clear();
            loadCategories();
            loadItems();
        } catch (RuntimeException e) {
            DialogUtils.showError("Database Error", "Failed to add category.", e);
        }
    }

    private void updateAveragePrice() {
        int total = 0;
        for (Item item : filteredItems) {
            if (item.getPrice() != null) {
                total += item.getPrice().intValue();
            }
        }
        int count = filteredItems.size();
        averageCatalogPriceLabel.setText(String.valueOf(count == 0 ? 0 : total / count));
    }

    private void applyFilter() {
        Category selected = filterCategoryComboBox.getValue();
        int categoryId = selected == null ? ItemFilter.ALL_CATEGORIES_ID : selected.getCategoryId();

        ItemFilter filter = new ItemFilter(categoryId, searchIteamFiled.getText());
        filteredItems.setPredicate(filter::matches);

        CategoryInventoryTitleLabel.setText("Category Inventory (" + filteredItems.size() + ")");
        updateAveragePrice();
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

    private void clearFields() {

        productNameField.clear();
        productPriceField.clear();
        productDescriptionArea.clear();
        productCategoryComboBox.getSelectionModel().clearSelection();
        selectedImage = null;
        productImageView.setImage(null);
        imageNameLabel.setText("No image selected");
    }

    @FXML
    private void searchForItem() {
        applyFilter();
    }

}
