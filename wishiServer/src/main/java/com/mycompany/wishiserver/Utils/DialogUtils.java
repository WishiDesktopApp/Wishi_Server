/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.Utils;

import com.mycompany.wishiserver.model.Item;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.Map;
import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

/**
 *
 * @author mohme
 */
public class DialogUtils {

    public static void showError(String title, String message, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Product");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("Do you want to delete this product?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // System.out.println("OK clicked");
            return true;
        } else {
            System.out.println("Cancel clicked");
            return false;
        }

    }

    public static Item showEditItemDialog(Item currentItem, Map<Integer, String> categoryNames) {
        TextField nameField = new TextField(currentItem.getName() != null ? currentItem.getName() : "");
        TextField priceField = new TextField(
                currentItem.getPrice() != null ? currentItem.getPrice().toPlainString() : "");
        TextField descriptionField = new TextField(
                currentItem.getDescription() != null ? currentItem.getDescription() : "");
        byte[][] imageData = {currentItem.getImageData()};
        Label imageNameLabel = new Label(imageData[0] == null ? "No image selected" : "Current image");
        Button chooseImageButton = new Button("Choose Image");
        chooseImageButton.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Choose Product Image");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
            File file = fileChooser.showOpenDialog(chooseImageButton.getScene().getWindow());
            if (file != null) {
                try {
                    imageData[0] = Files.readAllBytes(file.toPath());
                    imageNameLabel.setText(file.getName());
                } catch (IOException ex) {
                    showError("Image Error", "Could not read the selected image.", ex);
                }
            }
        });

        ComboBox<Integer> categoryComboBox = new ComboBox<>();
        if (categoryNames != null && !categoryNames.isEmpty()) {
            categoryComboBox.getItems().setAll(categoryNames.keySet());
        } else {
            categoryComboBox.getItems().add(currentItem.getCategoryId());
        }
        categoryComboBox.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer id) {
                if (id == null) {
                    return "";
                }
                if (categoryNames != null && categoryNames.containsKey(id)) {
                    return categoryNames.get(id);
                }
                return "Category #" + id;
            }

            @Override
            public Integer fromString(String string) {
                return null;
            }
        });
        categoryComboBox.setValue(currentItem.getCategoryId());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price (EGP):"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionField, 1, 2);
        grid.add(new Label("Image:"), 0, 3);
        grid.add(chooseImageButton, 1, 3);
        grid.add(imageNameLabel, 2, 3);
        grid.add(new Label("Category:"), 0, 4);
        grid.add(categoryComboBox, 1, 4);

        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Edit Item");
        alert.setHeaderText("Edit Item #" + currentItem.getItemId());
        alert.getDialogPane().setContent(grid);

        ButtonType confirmButtonType = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(confirmButtonType, ButtonType.CANCEL);

        Item[] resultHolder = new Item[1];
        Button confirmButton = (Button) alert.getDialogPane().lookupButton(confirmButtonType);
        confirmButton.addEventFilter(ActionEvent.ACTION, confirmEvent -> {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String description = descriptionField.getText().trim();
            Integer categoryId = categoryComboBox.getValue();

            if (name.isEmpty()) {
                showError("Invalid Input", "Name cannot be empty.",
                        new IllegalArgumentException("Please enter an item name."));
                confirmEvent.consume();
                return;
            }

            BigDecimal price;
            try {
                price = new BigDecimal(priceText);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Price cannot be negative.");
                }
            } catch (IllegalArgumentException ex) {
                showError("Invalid Price", "Please enter a valid price.", ex);
                confirmEvent.consume();
                return;
            }

            if (categoryId == null) {
                showError("Invalid Category", "Please select a category.",
                        new IllegalArgumentException("Category is required."));
                confirmEvent.consume();
                return;
            }

            resultHolder[0] = new Item(
                    currentItem.getItemId(),
                    name,
                    price,
                    description,
                    imageData[0],
                    categoryId);
        });

        alert.showAndWait();
        return resultHolder[0];
    }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(message);
        return alert.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .isPresent();
    }

}
