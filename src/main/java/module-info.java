module org.example.proyecto {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires jbcrypt;

    exports com.restaurante;

    opens com.restaurante.controller to javafx.fxml;
    opens com.restaurante.model.entity to javafx.base;
}
