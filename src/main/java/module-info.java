module cl.guardatodo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.guardatodo.controller to javafx.fxml;
    opens cl.guardatodo.model to javafx.base;
    exports cl.guardatodo;
}
