package cl.duoc.demo_tattoo;

import cl.duoc.demo_tattoo.controller.MainController;
import cl.duoc.demo_tattoo.dao.ClienteDaoImpl;
import cl.duoc.demo_tattoo.dao.TatuajeDaoImpl;
import cl.duoc.demo_tattoo.repository.ClienteRepository;
import cl.duoc.demo_tattoo.repository.TatuajeRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        ClienteRepository clientes = new ClienteRepository(new ClienteDaoImpl());
        TatuajeRepository tatuajes = new TatuajeRepository(new TatuajeDaoImpl());

        fxmlLoader.setControllerFactory(tipo -> new MainController(clientes, tatuajes));

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        double ancho = Math.min(980, bounds.getWidth() * 0.9);
        double alto = Math.min(680, bounds.getHeight() * 0.92);

        Scene scene = new Scene(fxmlLoader.load(), ancho, alto);

        URL cssUrl = HelloApplication.class.getResource("/cl/duoc/demo_tattoo/tintapp.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("TintApp");
        stage.setMinWidth(800);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.setX(bounds.getMinX() + (bounds.getWidth() - ancho) / 2);
        stage.setY(bounds.getMinY() + (bounds.getHeight() - alto) / 2);
        stage.show();
    }
}