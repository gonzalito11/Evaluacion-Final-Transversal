module cl.duoc.demo_tattoo {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.demo_tattoo to javafx.fxml;
    exports cl.duoc.demo_tattoo;
}