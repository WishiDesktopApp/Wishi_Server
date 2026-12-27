package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.Utils.DialogUtils;
import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.model.User;
import com.mycompany.wishiserver.network.Server;
import com.mycompany.wishiserver.service.UserService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.util.Callback;

public class ClientsStatusController {

    @FXML
    private Button navClientsButton;
    @FXML
    private Button navProductCategoryButton;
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
    private Label activeClientsCountLabel;
    @FXML
    private Label defenseTopologyLabel;
    @FXML
    private Label privacyGuardsLabel;
    @FXML
    private Label sessionIsolationLabel;
    @FXML
    private TableView<User> clientsTableView;
    @FXML
    private Label logGuardStatusLabel;
    @FXML
    private TextArea eventLogTextArea;
    @FXML
    private TableColumn<User, Integer> userIdColumn;
    @FXML
    private TableColumn<User, String> userNameColumn;
    @FXML
    private TableColumn<User, String> userStatusColumn;

    @FXML
    private TableColumn<User, Void> actionColumn;

    @FXML
    private TableColumn<User, LocalDate> birthDateColumn;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        navClientsButton.getStyleClass().remove("nav-button-active");
        navProductCategoryButton.getStyleClass().remove("nav-button-active");
        navClientsButton.getStyleClass().add("nav-button-active");
        Platform.runLater(() -> navClientsButton.requestFocus());
        Server.setOnStateChanged(this::refreshAll);
        updateServerUI();
        resizeTableColumns();
        setupColumnValues();
        loadUsers();
        ServerLogger.attachLogView(eventLogTextArea);
        actionColumn.setCellFactory(column -> new DeleteUserCell(this::deleteUser));
    }

    private void refreshAll() {
        updateServerUI();
        loadUsers();
    }

    private void updateServerUI() {
        updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel,
                headerEndpointLabel, stopServerGracefullyButton);
        activeClientsCountLabel.setText(String.valueOf(Server.getConnectedClientsCount()));
    }

    static void updateServerHeaderUI(Label headerStatus, Label daemonStatus, Label endpoint,
            Label headerEndpoint, Button toggleButton) {
        boolean running = Server.isServerRunning();
        String localEndpoint = Server.getLocalEndpoint();
        headerStatus.setText(running ? "SERVER RUNNING" : "SERVER STOPPED");
        daemonStatus.setText(running ? "ONLINE" : "OFFLINE");
        endpoint.setText("IP: " + localEndpoint);
        if (headerEndpoint != null) {
            headerEndpoint.setText(localEndpoint);
        }
        toggleButton.setText(running ? "Stop Server Gracefully" : "Start Server");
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

    private void loadUsers() {
        userService.loadUsersAsync()
                .thenAccept(users -> Platform.runLater(() -> showUsers(users)))
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    Platform.runLater(() -> DialogUtils.showError(
                            "Couldn't load users",
                            "Users could not be loaded.",
                            new Exception("Please check that the database server is running and try again.")));
                    return null;
                });
    }

    private void showUsers(List<User> users) {
        clientsTableView.setItems(FXCollections.observableArrayList(users));
    }

    private void deleteUser(User user) {
        boolean confirmed = DialogUtils.confirm(
                "Delete user",
                "Delete \"" + user.getName() + "\" and all of his data? This cannot be undone.");
        if (!confirmed) {
            return;
        }
        userService.deleteUserAsync(user.getUserId())
                .thenAccept(deleted -> Platform.runLater(this::loadUsers)) // refresh the table
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    Platform.runLater(() -> DialogUtils.showError(
                            "Couldn't delete user",
                            "The user could not be deleted.",
                            new Exception("Please check that the database server is running and try again.")));
                    return null;
                });
    }

    private void resizeTableColumns() {
        // Each column takes a share of the table width (the total stays a bit under 100% to leave room for the scrollbar)
        userIdColumn.prefWidthProperty().bind(clientsTableView.widthProperty().multiply(0.10));
        userNameColumn.prefWidthProperty().bind(clientsTableView.widthProperty().multiply(0.28));
        birthDateColumn.prefWidthProperty().bind(clientsTableView.widthProperty().multiply(0.20));
        userStatusColumn.prefWidthProperty().bind(clientsTableView.widthProperty().multiply(0.18));
        actionColumn.prefWidthProperty().bind(clientsTableView.widthProperty().multiply(0.25));
    }

    private <T> Callback<TableColumn.CellDataFeatures<User, T>, ObservableValue<T>> valueOf(Function<User, T> getter) {
        return cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue()));
    }

    private String statusText(User user) {
        return user.isOnline() ? "Online" : "Offline";
    }

    private void setupColumnValues() {
        userIdColumn.setCellValueFactory(valueOf(User::getUserId));
        userNameColumn.setCellValueFactory(valueOf(User::getName));
        birthDateColumn.setCellValueFactory(valueOf(User::getBirthDate));
        userStatusColumn.setCellValueFactory(valueOf(this::statusText));
        actionColumn.setCellFactory(column -> new DeleteUserCell(this::deleteUser));
    }

}
