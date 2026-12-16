module com.mycompany.wishiclient {
    requires javafx.controls;
    requires javafx.fxml;
    opens com.mycompany.wishiclient.controller to javafx.fxml;
    opens com.mycompany.wishiclient to javafx.fxml;
    exports com.mycompany.wishiclient;
}
