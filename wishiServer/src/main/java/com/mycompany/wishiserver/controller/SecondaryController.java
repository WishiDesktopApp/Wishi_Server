package com.mycompany.wishiserver.controller;

import com.mycompany.wishiserver.App;
import java.io.IOException;
import javafx.fxml.FXML;

public class SecondaryController {

    @FXML
    public static void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}