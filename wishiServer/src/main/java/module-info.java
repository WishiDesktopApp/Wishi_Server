module com.mycompany.wishiserver {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires derbyclient;

    requires java.sql;
    requires derbyclient;
    opens com.mycompany.wishiserver.controller to javafx.fxml;
    
    opens com.mycompany.wishiserver to javafx.fxml;
    exports com.mycompany.wishiserver;
}
