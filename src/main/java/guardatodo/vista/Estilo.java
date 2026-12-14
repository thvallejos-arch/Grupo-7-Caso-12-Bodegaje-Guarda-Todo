package guardatodo.vista;

import javafx.scene.*;
import javafx.scene.control.*;

class Estilo {
    static Scene escena(Parent raiz, int ancho, int alto) {
        Scene s = new Scene(raiz, ancho, alto);
        s.getStylesheets().add(css());
        return s;
    }
    static String css() { return Estilo.class.getResource("/estilos.css").toExternalForm(); }

    static boolean avisar(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.getDialogPane().getStylesheets().add(css());
        a.showAndWait();
        return a.getResult() == ButtonType.OK;
    }
    static void error(String mensaje) { avisar(Alert.AlertType.ERROR, mensaje); }
}
