package cl.sellos;

import cl.sellos.controller.MainController;
import cl.sellos.dao.CompradorDAO;
import cl.sellos.dao.MySqlCompradorDAO;
import cl.sellos.dao.MySqlOrdenDAO;
import cl.sellos.dao.OrdenDAO;
import cl.sellos.repository.SelloRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/** Clase de inicio: arma las dependencias (DAO -> Repository) y carga la vista principal. */
public class Main extends Application {

    public static String css() {
        return Objects.requireNonNull(Main.class.getResource("/css/estilos.css")).toExternalForm();
    }

    @Override
    public void start(Stage stage) throws IOException {
        OrdenDAO ordenDAO = new MySqlOrdenDAO();
        CompradorDAO compradorDAO = new MySqlCompradorDAO();
        SelloRepository repositorio = new SelloRepository(ordenDAO, compradorDAO);   // inyección por interfaz

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/main.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repositorio));
        Scene scene = new Scene(loader.load(), 980, 620);
        scene.getStylesheets().add(css());

        stage.setTitle("Solicitudes de sellos");
        stage.setMinWidth(820);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
