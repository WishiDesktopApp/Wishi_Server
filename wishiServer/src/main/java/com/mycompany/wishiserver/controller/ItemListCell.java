/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.model.Item;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ListCell;

/**
 *
 * @author mohme
 */
public class ItemListCell extends ListCell<Item> {

    private final Map<Integer, String> categoryNames;
    private final Runnable onItemUpdated;
    private Node root;
    private CategoryItemRowController rowController;

    public ItemListCell(Map<Integer, String> categoryNames, Runnable onItemUpdated) {
        this.categoryNames = categoryNames;
        this.onItemUpdated = onItemUpdated;
        try {
            FXMLLoader loader = new FXMLLoader(
                    ItemListCell.class.getResource("/com/mycompany/wishiserver/view/category-item-row.fxml"));
            root = loader.load();
            rowController = loader.getController();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        selectedProperty().addListener((obs, was, isNow) -> rowController.setDetailsVisible(isNow));
    }

    @Override
    protected void updateItem(Item item, boolean empty) {
        super.updateItem(item, empty);
        getStyleClass().remove("catalog-row-divider");
        if (empty || item == null) {
            setGraphic(null);
        } else {
            rowController.setData(item, categoryNames, onItemUpdated);
            rowController.setDetailsVisible(isSelected());
            setGraphic(root);
            boolean hasNextItem = getListView() != null
                    && getIndex() < getListView().getItems().size() - 1;
            if (hasNextItem) {
                getStyleClass().add("catalog-row-divider");
            }
        }
    }

}
