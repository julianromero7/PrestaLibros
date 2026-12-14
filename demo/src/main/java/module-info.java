module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.demo to javafx.fxml;
    exports com.example.demo;

    opens com.example.demo.modelo to javafx.fxml;
    exports com.example.demo.modelo;

    opens com.example.demo.controlador to javafx.fxml;
}