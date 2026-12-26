module com.mycompany.wishiserver {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires derbyclient;
    requires java.base;
    requires javafx.graphics;
    requires jakarta.json.bind;
    requires jakarta.json;
    requires org.eclipse.yasson;
    requires org.eclipse.parsson;

    opens com.mycompany.wishiserver.controller to javafx.fxml;
    opens com.mycompany.wishiserver.handler to org.eclipse.yasson;
    opens com.mycompany.wishiserver.model to org.eclipse.yasson;
    opens com.mycompany.wishiserver.network to org.eclipse.yasson;

    opens com.mycompany.wishiserver to javafx.fxml;

    exports com.mycompany.wishiserver;
    exports com.mycompany.wishiserver.model;
    exports com.mycompany.wishiserver.network;
}
