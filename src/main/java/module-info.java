module cl.duoc.demo_tattoo {
    requires javafx.controls;
    requires javafx.fxml;
    // Agrega aquí si usas MySQL JDBC: requires java.sql;

    opens cl.duoc.demo_tattoo to javafx.fxml, javafx.graphics;
    opens cl.duoc.demo_tattoo.controller to javafx.fxml;

    exports cl.duoc.demo_tattoo;
    exports cl.duoc.demo_tattoo.controller;
    exports cl.duoc.demo_tattoo.model;
}