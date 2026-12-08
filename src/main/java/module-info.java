module cl.sellos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // El driver de MySQL se registra solo (ServiceLoader) al estar en el module path.
    opens cl.sellos.controller to javafx.fxml;
    exports cl.sellos;
}
