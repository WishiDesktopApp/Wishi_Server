package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.model.Category;
import com.mycompany.wishiserver.model.Item;
import com.mycompany.wishiserver.model.ItemListData;
import com.mycompany.wishiserver.model.ItemService;
import com.mycompany.wishiserver.model.Server;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;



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
    private ComboBox<Category> filterCategoryComboBox;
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
    
    private  ItemService itemService = new ItemService();
    
    private static final int ALL_CATEGORIES_ID = 0;
    private final ObservableList<Item> allItems = FXCollections.observableArrayList();
    private final FilteredList<Item> filteredItems = new FilteredList<>(allItems);

    
   
    @FXML
    private void initialize() {
        Platform.runLater(() -> navProductCategoryButton.requestFocus());
        updateServerUI();
        setupListAndFilter();
        loadItems();
    }

    private void updateServerUI() {
        ClientsStatus.updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel, stopServerGracefullyButton);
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
    private void handleInsertProduct(ActionEvent event) {
        // TODO
    }

    @FXML
    private void handleFilterCategory(ActionEvent event) {
       applyFilter();
    }
    
    private void applyFilter() {
        
        Category selected = filterCategoryComboBox.getValue();
        String text = filterCatalogField.getText() == null
            ? "" : filterCatalogField.getText().trim().toLowerCase();

        filteredItems.setPredicate(item -> {
            boolean categoryMatches = selected == null
                || selected.getCategoryId() == ALL_CATEGORIES_ID
                || item.getCategoryId() == selected.getCategoryId();
            boolean textMatches = text.isEmpty()
                || item.getName().toLowerCase().contains(text);
            return categoryMatches && textMatches;
        });

        CategoryInventoryTitleLabel.setText("Category Inventory (" + filteredItems.size() + ")");
    }

   
}