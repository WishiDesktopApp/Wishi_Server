module com.mycompany.wishiserver {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.wishiserver.controller to javafx.fxml;
    
    opens com.mycompany.wishiserver to javafx.fxml;
    exports com.mycompany.wishiserver;
}
