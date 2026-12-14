package guardatodo.vista;

import guardatodo.dao.*;
import guardatodo.modelo.*;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.*;

public class FormularioVista {
    private final Arriendo original; // null cuando es un registro nuevo
    private final ArriendoDAO dao = new ArriendoDAO();
    private final ClienteDAO clientes = new ClienteDAO();

    private TextField codigo = new TextField();
    private TextField meses = new TextField();
    private TextField metros = new TextField();
    private TextField rut = new TextField();
    private TextField nombre = new TextField();
    private TextField telefono = new TextField();
    private ComboBox<String> tipo = new ComboBox<>();
    private ComboBox<Integer> pies = new ComboBox<>();
    private ComboBox<Cliente> cliente = new ComboBox<>();
    private CheckBox clienteNuevo = new CheckBox("Registrar cliente nuevo");
    private CheckBox climatizada = new CheckBox("Climatizada");
    private CheckBox seguro = new CheckBox("Con seguro");
    private DatePicker fecha = new DatePicker(LocalDate.now());
    private Stage ventana = new Stage();

    public FormularioVista(Arriendo original) { this.original = original; }

    public void mostrar() {
        tipo.getItems().addAll("Bodega", "Contenedor");
        pies.getItems().addAll(10, 20, 40);
        fecha.setEditable(false);
        try { cliente.getItems().setAll(clientes.listar()); }
        catch (SQLException ex) { Estilo.error("Error de base de datos: " + ex.getMessage()); return; }

        GridPane grilla = new GridPane();
        grilla.addRow(0, new Label("Código (BG-0001)"), codigo);
        grilla.addRow(1, new Label("Tipo"), tipo);
        grilla.addRow(2, new Label("Fecha de inicio"), fecha);
        grilla.addRow(3, new Label("Meses (1 a 36)"), meses);
        grilla.addRow(4, new Label("Metros (1 a 30)"), metros);
        grilla.addRow(5, new Label(""), climatizada);
        grilla.addRow(6, new Label("Tamaño en pies"), pies);
        grilla.addRow(7, new Label(""), seguro);
        grilla.addRow(8, new Label("Cliente"), cliente);
        grilla.addRow(9, new Label(""), clienteNuevo);
        grilla.addRow(10, new Label("RUT (11111111-1)"), rut);
        grilla.addRow(11, new Label("Nombre"), nombre);
        grilla.addRow(12, new Label("Teléfono (9 dígitos)"), telefono);

        Button guardar = new Button("Guardar");
        guardar.setOnAction(e -> guardar());
        grilla.addRow(13, new Label(""), guardar);

        tipo.setOnAction(e -> habilitar());
        clienteNuevo.setOnAction(e -> habilitar());
        if (original != null) cargarDatos();
        habilitar();

        grilla.setHgap(10);
        grilla.setVgap(8);
        grilla.setPadding(new Insets(15));
        ventana.setTitle(original == null ? "Registrar arriendo" : "Editar arriendo");
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setScene(Estilo.escena(grilla, 480, 580));
        ventana.showAndWait();
    }

    // RF6: solo se habilitan los datos del tipo elegido
    private void habilitar() {
        boolean bodega = "Bodega".equals(tipo.getValue());
        boolean contenedor = "Contenedor".equals(tipo.getValue());
        metros.setDisable(!bodega);
        climatizada.setDisable(!bodega);
        pies.setDisable(!contenedor);
        seguro.setDisable(!contenedor);
        boolean nuevo = clienteNuevo.isSelected();
        cliente.setDisable(nuevo);
        rut.setDisable(!nuevo);
        nombre.setDisable(!nuevo);
        telefono.setDisable(!nuevo);
    }

    private void cargarDatos() {
        codigo.setText(original.getCodigo());
        codigo.setDisable(true);
        tipo.setValue(original.getTipo());
        fecha.setValue(original.getFechaInicio());
        meses.setText(String.valueOf(original.getMeses()));
        for (Cliente c : cliente.getItems()) {
            if (c.getRut().equals(original.getCliente().getRut())) {
                cliente.setValue(c);
            }
        }
        if (original instanceof ArriendoBodega) {
            ArriendoBodega b = (ArriendoBodega) original;
            metros.setText(String.valueOf(b.getMetros()));
            climatizada.setSelected(b.isClimatizada());
        } else {
            ArriendoContenedor k = (ArriendoContenedor) original;
            pies.setValue(k.getPies());
            seguro.setSelected(k.isSeguro());
        }
    }

    private int entero(TextField campo, String dato) {
        try { return Integer.parseInt(campo.getText().trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(dato + ": ingresa un número entero"); }
    }

    private void guardar() {
        try {
            Cliente c = cliente.getValue();
            if (clienteNuevo.isSelected()) {
                c = new Cliente(rut.getText().trim().toUpperCase(), nombre.getText().trim(),
                        telefono.getText().trim());
            }
            String cod = codigo.getText().trim().toUpperCase();
            if (tipo.getValue() == null) throw new IllegalArgumentException("Elige el tipo de arriendo");
            Arriendo a;
            if (tipo.getValue().equals("Bodega")) {
                a = new ArriendoBodega(cod, c, fecha.getValue(), entero(meses, "Meses"),
                        entero(metros, "Metros"), climatizada.isSelected());
            } else {
                if (pies.getValue() == null) throw new IllegalArgumentException("Elige el tamaño del contenedor");
                a = new ArriendoContenedor(cod, c, fecha.getValue(), entero(meses, "Meses"),
                        pies.getValue(), seguro.isSelected());
            }
            if (original == null && dao.existe(cod))
                throw new IllegalArgumentException("El código " + cod + " ya existe. Usa otro");
            if (clienteNuevo.isSelected()) {
                for (Cliente otro : cliente.getItems()) {
                    if (otro.getRut().equals(c.getRut())) {
                        throw new IllegalArgumentException("Ese RUT ya está registrado. Elígelo en la lista");
                    }
                }
                clientes.insertar(c);
            }
            if (original == null) dao.insertar(a);
            else dao.actualizar(a);
            ventana.close();
        } catch (IllegalArgumentException ex) {
            Estilo.error(ex.getMessage());
        } catch (SQLException ex) {
            Estilo.error("Error de base de datos: " + ex.getMessage());
        }
    }
}
