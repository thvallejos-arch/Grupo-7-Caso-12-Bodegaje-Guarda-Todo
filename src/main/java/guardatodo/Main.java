package guardatodo;

import guardatodo.vista.PrincipalVista;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override public void start(Stage stage) { new PrincipalVista().mostrar(stage); }
    public static void main(String[] args) { launch(args); }
}
