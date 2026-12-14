module com.example.fitcontroll {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.fitcontroll to javafx.fxml;
    exports com.example.fitcontroll;
}