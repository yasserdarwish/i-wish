module com.iwish {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires derbyclient;
    requires java.base;
    requires java.desktop;
    requires javafx.media;
    
    requires com.google.gson;

    opens com.iwish to javafx.fxml;
    opens com.iwish.controllers to javafx.fxml;
    opens com.iwish.model to com.google.gson;
    opens com.iwish.network to com.google.gson;
    exports com.iwish;
}
