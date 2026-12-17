package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;


public class ClientsStatus {
    
    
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

    private void initialize() {
     Platform.runLater(() -> navClientsButton.requestFocus());
    }


    @FXML
    private void handleShowClients(ActionEvent event) {
        try {
            App.setRoot("clients-status");
        } catch (IOException ex) {
            System.getLogger(ClientsStatus.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @FXML
    private void handleShowProductCategory(ActionEvent event) {
        try {
            App.setRoot("product-category");
        } catch (IOException ex) {
            System.getLogger(ClientsStatus.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }


    @FXML
    private void handleStopServerGracefully(ActionEvent event) {
        // TODO
    }
}
