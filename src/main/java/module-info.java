module com.iwish {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires derbyclient;
    requires java.base;

    opens com.iwish to javafx.fxml;
    opens com.iwish.controllers to javafx.fxml;
    exports com.iwish;
}
