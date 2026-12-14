module cl.duoc.demo_tattoo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.demo_tattoo to javafx.fxml;
    opens cl.duoc.demo_tattoo.controller to javafx.fxml;
    opens cl.duoc.demo_tattoo.model to javafx.base;

    exports cl.duoc.demo_tattoo;
    exports cl.duoc.demo_tattoo.controller;
    exports cl.duoc.demo_tattoo.model;
    exports cl.duoc.demo_tattoo.dao;
    exports cl.duoc.demo_tattoo.repository;
    exports cl.duoc.demo_tattoo.conexion;
}