module com.example.fitcontroll {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.fitcontroll to javafx.fxml;
    exports com.example.fitcontroll;
}