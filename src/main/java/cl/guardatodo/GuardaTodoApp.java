package cl.guardatodo;

import cl.guardatodo.controller.BodegaController;
import cl.guardatodo.dao.BodegaDao;
import cl.guardatodo.dao.ClienteDao;
import cl.guardatodo.dao.MySqlBodegaDao;
import cl.guardatodo.dao.MySqlClienteDao;
import cl.guardatodo.repository.BodegaRepository;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GuardaTodoApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        BodegaDao bodegaDao = new MySqlBodegaDao();
        ClienteDao clienteDao = new MySqlClienteDao();
        BodegaRepository repository = new BodegaRepository(bodegaDao, clienteDao);

        FXMLLoader loader = new FXMLLoader(
                GuardaTodoApp.class.getResource("/cl/guardatodo/view/bodega-view.fxml"));
        Scene scene = new Scene(loader.load());
        BodegaController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("Guarda Todo | Gestión de bodegas");
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
