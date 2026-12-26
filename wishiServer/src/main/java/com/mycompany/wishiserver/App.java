package com.mycompany.wishiserver;

import com.mycompany.wishiserver.network.Server;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("clients-status"), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Server.stopRunningServer();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
    String path = "/com/mycompany/wishiserver/view/" + fxml + ".fxml";
    var url = App.class.getResource(path);
    if (url == null) {
        throw new IllegalArgumentException("FXML resource not found on classpath: " + path);
    }
    FXMLLoader fxmlLoader = new FXMLLoader(url);
    return fxmlLoader.load();
}

    public static void main(String[] args) {
        launch();
    }

}