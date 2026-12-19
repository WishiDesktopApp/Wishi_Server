package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.Utils.DialogUtils;
import com.mycompany.wishiserver.App;
import com.mycompany.wishiserver.model.Server;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;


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
    private TableView<?> clientsTableView;
    @FXML
    private TableColumn<?, ?> sessionColumn;
    @FXML
    private TableColumn<?, ?> clientHostColumn;
    @FXML
    private TableColumn<?, ?> ipPortColumn;
    @FXML
    private TableColumn<?, ?> userColumn;
    @FXML
    private TableColumn<?, ?> currentViewColumn;
    @FXML
    private TableColumn<?, ?> statusColumn;
    @FXML
    private TableColumn<?, ?> actionColumn;
    @FXML
    private Label logGuardStatusLabel;
    @FXML
    private TextArea eventLogTextArea;

    @FXML
    private void initialize() {
        Platform.runLater(() -> navClientsButton.requestFocus());
        updateServerUI();
    }

    private void updateServerUI() {
        updateServerHeaderUI(headerServerStatusLabel, daemonStatusLabel, endpointLabel, stopServerGracefullyButton);
        activeClientsCountLabel.setText(String.valueOf(Server.getConnectedClientsCount()));
    }

    static void updateServerHeaderUI(Label headerStatus, Label daemonStatus, Label endpoint, Button toggleButton) {
        boolean running = Server.isServerRunning();
        headerStatus.setText(running ? "SERVER RUNNING" : "SERVER STOPPED");
        daemonStatus.setText(running ? "ONLINE" : "OFFLINE");
        endpoint.setText("Port: " + Server.PORT);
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
        boolean started = Server.toggleServer();
        updateServerUI();
        if (started) {
            eventLogTextArea.appendText("Server started on port " + Server.PORT + ".\n");
        } else {
            eventLogTextArea.appendText("Server stopped gracefully.\n");
        }
    }
}
