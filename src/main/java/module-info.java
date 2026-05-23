module com.wordrush {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;

    opens com.wordrush to javafx.fxml;
    opens com.wordrush.controller to javafx.fxml;
    opens com.wordrush.model to javafx.base;

    exports com.wordrush;
    exports com.wordrush.controller;
    exports com.wordrush.model;
    exports com.wordrush.util;
}