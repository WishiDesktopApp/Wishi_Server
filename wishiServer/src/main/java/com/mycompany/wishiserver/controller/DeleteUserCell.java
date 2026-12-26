/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.controller;

/**
 *
 * @author mohme
 */
import com.mycompany.wishiserver.Utils.DialogUtils;
import com.mycompany.wishiserver.model.User;
import java.io.IOException;
import javafx.scene.control.TableCell;

import java.util.function.Consumer;
import javafx.application.Platform;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;

public class DeleteUserCell extends TableCell<User, Void> {

    private final Consumer<User> onDeleteUser;
    private Node root;
    @FXML
    private Button deleteUserButton;

    public DeleteUserCell(Consumer<User> onDropSession) {
        this.onDeleteUser = onDropSession;
        try {
            FXMLLoader loader = new FXMLLoader(
                    DeleteUserCell.class.getResource("/com/mycompany/wishiserver/view/delete_user_cell.fxml"));
            loader.setController(this);   // the cell itself handles the button's onAction
            root = loader.load();
        } catch (IOException ex) {
            ex.printStackTrace();
            Platform.runLater(() -> DialogUtils.showError(
                    "Display error",
                    "The action button could not be displayed.",
                    new Exception("Please restart the application.")));
        }
    }

    @Override
    protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        setGraphic(empty || root == null ? null : root);
    }

    @FXML
    private void handleDeleteUser() {
        User user = getTableRow() == null ? null : getTableRow().getItem();
        if (user != null) {
            onDeleteUser.accept(user);   // calls ClientsStatusController.deleteUser
        }

    }

}
