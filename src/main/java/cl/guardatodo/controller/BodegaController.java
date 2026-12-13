package cl.guardatodo.controller;

import cl.guardatodo.model.Bodega;
import cl.guardatodo.model.BodegaComercial;
import cl.guardatodo.model.BodegaPersonal;
import cl.guardatodo.model.Cliente;
import cl.guardatodo.model.EstadoArriendo;
import cl.guardatodo.repository.BodegaRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class BodegaController {
    @FXML private TableView<Bodega> bodegaTable;
    @FXML private TableColumn<Bodega, String> codigoColumn;
    @FXML private TableColumn<Bodega, String> tipoColumn;
    @FXML private TableColumn<Bodega, String> detalleColumn;
    @FXML private TableColumn<Bodega, String> superficieColumn;
    @FXML private TableColumn<Bodega, String> estadoColumn;
    @FXML private TableColumn<Bodega, String> clienteColumn;
    @FXML private TableColumn<Bodega, String> tarifaColumn;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Button advanceStatusButton;
    @FXML private TextField searchField;
    @FXML private TextField codigoField;
    @FXML private TextField descripcionField;
    @FXML private TextField superficieField;
    @FXML private TextField tarifaField;
    @FXML private TextField detalleField;
    @FXML private ComboBox<String> tipoCombo;
    @FXML private ComboBox<Cliente> clienteCombo;
    @FXML private Label detailLabel;
    @FXML private Label formTitle;
    @FXML private Label estadoFormLabel;

    private final ObservableList<Bodega> bodegas = FXCollections.observableArrayList();
    private final FilteredList<Bodega> bodegasFiltradas = new FilteredList<>(bodegas);
    private BodegaRepository repository;
    private Bodega seleccionada;

    @FXML
    private void initialize() {
        codigoColumn.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        tipoColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        detalleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetalleTipo()));
        superficieColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSuperficieM2().toPlainString()));
        estadoColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEstado().getNombre()));
        clienteColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente() == null ? "Sin asignar" : cell.getValue().getCliente().getNombre()));
        tarifaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(formatCurrency(cell.getValue().calcularTarifaMensual())));
        bodegaTable.setItems(bodegasFiltradas);
        bodegaTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(Bodega bodega, boolean empty) {
                super.updateItem(bodega, empty);
                getStyleClass().removeAll("row-reservado", "row-ocupado",
                        "row-por-desocupar", "row-liberado");
                if (!empty && bodega != null) {
                    String style = "row-" + bodega.getEstado().name()
                            .toLowerCase(Locale.ROOT).replace('_', '-');
                    getStyleClass().add(style);
                }
            }
        });
        tipoCombo.setItems(FXCollections.observableArrayList("PERSONAL", "COMERCIAL"));
        tipoCombo.getSelectionModel().selectFirst();
        tipoCombo.valueProperty().addListener((observable, oldValue, newValue) -> updateDetailPrompt(newValue));
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterRows(newValue));
        bodegaTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        populateForm(newValue);
                    }
                });
        updateDetailPrompt(tipoCombo.getValue());
        updateFormControls();
    }

    public void setRepository(BodegaRepository repository) {
        this.repository = repository;
        try {
            clienteCombo.setItems(FXCollections.observableArrayList(repository.listarClientes()));
            refreshRows();
        } catch (SQLException exception) {
            showError("No se pudo conectar con MySQL. Verifique la base de datos y la configuración.",
                    exception.getMessage());
        }
    }

    @FXML
    private void saveBodega() {
        if (seleccionada != null && seleccionada.getEstado() == EstadoArriendo.LIBERADO) {
            showError("Un arriendo liberado no se puede editar.", null);
            return;
        }
        try {
            Bodega bodega = buildFromForm();
            if (seleccionada == null) {
                repository.crear(bodega);
                showInfo("Bodega creada correctamente.");
            } else {
                bodega.setId(seleccionada.getId());
                if (!repository.actualizar(bodega)) {
                    showError("No se encontró la bodega para actualizar.", null);
                    return;
                }
                showInfo("Bodega actualizada correctamente.");
            }
            refreshRows();
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage(), null);
        } catch (SQLException exception) {
            showError("No se pudo guardar la bodega.", exception.getMessage());
        }
    }

    @FXML
    private void deleteBodega() {
        if (seleccionada == null) {
            showError("Seleccione una bodega de la tabla antes de eliminar.", null);
            return;
        }
        if (seleccionada.getEstado() == EstadoArriendo.LIBERADO) {
            showError("Un arriendo liberado no se puede eliminar.", null);
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la bodega " + seleccionada.getCodigo() + "?", ButtonType.CANCEL, ButtonType.OK);
        confirmation.setHeaderText("Confirmar eliminación");
        confirmation.showAndWait().filter(button -> button == ButtonType.OK).ifPresent(button -> {
            try {
                if (repository.eliminar(seleccionada.getId())) {
                    showInfo("Bodega eliminada correctamente.");
                    refreshRows();
                    clearForm();
                } else {
                    showError("La bodega ya no existe en la base de datos.", null);
                }
            } catch (SQLException exception) {
                showError("No se pudo eliminar la bodega.", exception.getMessage());
            }
        });
    }

    @FXML
    private void advanceStatus() {
        if (seleccionada == null) {
            showError("Seleccione un arriendo para avanzar su estado.", null);
            return;
        }
        if (!seleccionada.getEstado().puedeAvanzar()) {
            showError("El arriendo ya está liberado.", null);
            return;
        }

        int id = seleccionada.getId();
        try {
            if (!repository.avanzarEstado(seleccionada)) {
                showError("No se pudo avanzar el estado. Actualice la tabla e intente de nuevo.", null);
                refreshRows();
                return;
            }
            refreshRows();
            Bodega actualizada = bodegas.stream()
                    .filter(bodega -> bodega.getId() == id)
                    .findFirst().orElse(null);
            if (actualizada == null) {
                clearForm();
            } else {
                bodegaTable.getSelectionModel().select(actualizada);
            }
            showInfo("Estado actualizado.");
        } catch (SQLException exception) {
            showError("No se pudo avanzar el estado.", exception.getMessage());
        }
    }

    @FXML
    private void openDetailView() {
        if (seleccionada == null) {
            showError("Seleccione una bodega para ver sus detalles.", null);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/guardatodo/view/bodega-detail-view.fxml"));
            Scene scene = new Scene(loader.load());
            BodegaDetailController detailController = loader.getController();
            detailController.setBodega(seleccionada);

            Stage detailStage = new Stage();
            detailStage.setTitle("Detalle de bodega " + seleccionada.getCodigo());
            detailStage.initOwner(bodegaTable.getScene().getWindow());
            detailStage.initModality(Modality.WINDOW_MODAL);
            detailStage.setScene(scene);
            detailStage.setResizable(false);
            detailStage.showAndWait();
        } catch (IOException exception) {
            showError("No se pudo abrir la vista de detalle.", exception.getMessage());
        }
    }

    @FXML
    private void clearForm() {
        seleccionada = null;
        bodegaTable.getSelectionModel().clearSelection();
        codigoField.clear();
        descripcionField.clear();
        superficieField.clear();
        tarifaField.clear();
        detalleField.clear();
        tipoCombo.getSelectionModel().selectFirst();
        clienteCombo.getSelectionModel().clearSelection();
        formTitle.setText("Nueva bodega");
        estadoFormLabel.setText(EstadoArriendo.RESERVADO.getNombre());
        updateFormControls();
    }

    @FXML
    private void refreshRows() {
        try {
            bodegas.setAll(repository.listar());
            filterRows(searchField.getText());
        } catch (SQLException exception) {
            showError("No se pudieron cargar las bodegas.", exception.getMessage());
        }
    }

    private Bodega buildFromForm() {
        String codigo = codigoField.getText().trim();
        String descripcion = descripcionField.getText().trim();
        String detalle = detalleField.getText().trim();
        if (codigo.isEmpty() || descripcion.isEmpty() || detalle.isEmpty()) {
            throw new IllegalArgumentException("Complete código, descripción y detalle del tipo.");
        }
        if (tipoCombo.getValue() == null) {
            throw new IllegalArgumentException("Seleccione el tipo de la bodega.");
        }

        BigDecimal superficie;
        BigDecimal tarifa;
        try {
            superficie = new BigDecimal(superficieField.getText().trim());
            tarifa = new BigDecimal(tarifaField.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Superficie y tarifa deben ser números válidos.");
        }
        if (superficie.signum() <= 0 || tarifa.signum() <= 0) {
            throw new IllegalArgumentException("Superficie y tarifa deben ser mayores que cero.");
        }

        Cliente cliente = clienteCombo.getValue();
        EstadoArriendo estado = seleccionada == null
                ? EstadoArriendo.RESERVADO
                : seleccionada.getEstado();
        if ("PERSONAL".equals(tipoCombo.getValue())) {
            return new BodegaPersonal(0, codigo, descripcion, superficie, tarifa,
                    estado, cliente, detalle);
        }
        return new BodegaComercial(0, codigo, descripcion, superficie, tarifa,
                estado, cliente, detalle);
    }

    private void populateForm(Bodega bodega) {
        seleccionada = bodega;
        formTitle.setText("Editar bodega " + bodega.getCodigo());
        codigoField.setText(bodega.getCodigo());
        descripcionField.setText(bodega.getDescripcion());
        superficieField.setText(bodega.getSuperficieM2().toPlainString());
        tarifaField.setText(bodega.getTarifaBase().toPlainString());
        detalleField.setText(bodega.getDetalleTipo());
        tipoCombo.setValue(bodega.getTipo());
        estadoFormLabel.setText(bodega.getEstado().getNombre());
        clienteCombo.setValue(bodega.getCliente());
        updateFormControls();
    }

    private void updateFormControls() {
        boolean liberado = seleccionada != null
                && seleccionada.getEstado() == EstadoArriendo.LIBERADO;
        boolean haySeleccion = seleccionada != null;

        codigoField.setDisable(liberado);
        descripcionField.setDisable(liberado);
        superficieField.setDisable(liberado);
        tarifaField.setDisable(liberado);
        detalleField.setDisable(liberado);
        tipoCombo.setDisable(liberado);
        clienteCombo.setDisable(liberado);
        saveButton.setDisable(liberado);
        deleteButton.setDisable(!haySeleccion || liberado);
        advanceStatusButton.setDisable(!haySeleccion || liberado);
    }

    private void filterRows(String criterion) {
        String normalized = criterion == null ? "" : criterion.trim().toLowerCase(Locale.ROOT);
        bodegasFiltradas.setPredicate(bodega -> normalized.isEmpty()
                || bodega.getCodigo().toLowerCase(Locale.ROOT).contains(normalized)
                || bodega.getDescripcion().toLowerCase(Locale.ROOT).contains(normalized)
                || bodega.getTipo().toLowerCase(Locale.ROOT).contains(normalized)
                || (bodega.getCliente() != null
                    && bodega.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(normalized)));
    }

    private void updateDetailPrompt(String tipo) {
        if ("PERSONAL".equals(tipo)) {
            detailLabel.setText("Nivel de seguridad");
            detalleField.setPromptText("Ej.: estándar, reforzado");
        } else {
            detailLabel.setText("Tipo de acceso");
            detalleField.setPromptText("Ej.: carga, horario extendido");
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(amount);
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showError(String message, String detail) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Guarda Todo");
        if (detail != null && !detail.isBlank()) {
            alert.setContentText(message + "\n" + detail);
        }
        alert.showAndWait();
    }
}
