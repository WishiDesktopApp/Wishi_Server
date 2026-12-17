package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class ClientsStatus {
    
    
    @FXML
    private Button navClientsButton;

    @FXML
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
    private void handleStopServer(ActionEvent event) {
        // TODO
    }

    @FXML
    private void handleStopServerGracefully(ActionEvent event) {
        // TODO
    }
}
