module com.example.fitcontroll {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.fitcontroll.controller to javafx.fxml;

    exports com.example.fitcontroll;
}