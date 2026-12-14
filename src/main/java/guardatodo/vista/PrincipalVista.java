package guardatodo.vista;

import guardatodo.dao.ArriendoDAO;
import guardatodo.modelo.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class PrincipalVista {
    private final ArriendoDAO dao = new ArriendoDAO();
    private List<Arriendo> datos = new ArrayList<>();
    private TextField buscar = new TextField();
    private final TableView<Arriendo> tabla = new TableView<>();
    private final Button nuevo = new Button("Registrar"), editar = new Button("Editar"),
            eliminar = new Button("Eliminar"), avanzar = new Button("Avanzar estado");

    public void mostrar(Stage stage) {
        columna("Código", "codigo");
        columna("Tipo", "tipo");
        columna("Cliente", "cliente");
        columna("Estado", "estado");
        columna("Valor mensual", "valorMensual");
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        buscar.setPromptText("Buscar por código, RUT o nombre");
        buscar.textProperty().addListener((o, antes, ahora) -> filtrar());

        // I2: un estilo distinto por estado
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override protected void updateItem(Arriendo a, boolean vacia) {
                super.updateItem(a, vacia);
                getStyleClass().removeAll("RESERVADO", "OCUPADO", "POR_DESOCUPAR", "LIBERADO");
                setTooltip(null);
                if (!vacia && a != null) {
                    getStyleClass().add(a.getEstado().name());
                    setTooltip(new Tooltip(a.detalleCobro()));
                }
            }
        });
        tabla.getSelectionModel().selectedItemProperty().addListener((o, x, y) -> botones());

        nuevo.setOnAction(e -> { new FormularioVista(null).mostrar(); cargar(); });
        editar.setOnAction(e -> { new FormularioVista(seleccionado()).mostrar(); cargar(); });
        eliminar.setOnAction(e -> {
            Arriendo a = seleccionado();
            if (!Estilo.avisar(AlertType.CONFIRMATION, "¿Eliminar el arriendo " + a.getCodigo() + "?")) return;
            try { dao.eliminar(a.getCodigo()); cargar(); }
            catch (SQLException ex) { Estilo.error("No se pudo eliminar: " + ex.getMessage()); }
        });
        // R1: solo se avanza al estado siguiente
        avanzar.setOnAction(e -> {
            Arriendo a = seleccionado();
            try {
                dao.cambiarEstado(a.getCodigo(), a.getEstado().siguiente());
                cargar();
            } catch (SQLException ex) { Estilo.error("No se pudo cambiar el estado: " + ex.getMessage()); }
        });

        Label titulo = new Label("Bodegaje Guarda Todo");
        titulo.getStyleClass().add("titulo");
        VBox raiz = new VBox(10, titulo, buscar, tabla, new HBox(10, nuevo, editar, eliminar, avanzar));
        raiz.setPadding(new Insets(15));
        VBox.setVgrow(tabla, Priority.ALWAYS);
        stage.setTitle("Guarda Todo");
        stage.setScene(Estilo.escena(raiz, 850, 500));
        stage.show();
        cargar();
    }

    private void columna(String titulo, String atributo) {
        TableColumn<Arriendo, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(new PropertyValueFactory<>(atributo));
        tabla.getColumns().add(c);
    }

    private void filtrar() {
        String texto = buscar.getText().trim().toLowerCase();
        tabla.getSelectionModel().clearSelection();
        tabla.getItems().clear();
        for (Arriendo a : datos) {
            String linea = a.getCodigo() + " " + a.getCliente();
            if (linea.toLowerCase().contains(texto)) {
                tabla.getItems().add(a);
            }
        }
    }

    private Arriendo seleccionado() { return tabla.getSelectionModel().getSelectedItem(); }

    private void botones() {
        Arriendo a = seleccionado();
        boolean bloqueado = a == null || a.getEstado() == EstadoArriendo.LIBERADO;
        editar.setDisable(bloqueado);
        eliminar.setDisable(bloqueado);
        avanzar.setDisable(bloqueado);
    }
    private void cargar() {
        try {
            datos = dao.listar();
            filtrar();
        } catch (SQLException ex) { Estilo.error("Error de base de datos: " + ex.getMessage()); }
        botones();
    }
}
