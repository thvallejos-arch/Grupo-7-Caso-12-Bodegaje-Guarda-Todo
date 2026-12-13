package cl.guardatodo.controller;

import cl.guardatodo.model.Bodega;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class BodegaDetailController {
    @FXML private Label codigoLabel;
    @FXML private Label tipoLabel;
    @FXML private Label descripcionLabel;
    @FXML private Label superficieLabel;
    @FXML private Label detalleLabel;
    @FXML private Label estadoLabel;
    @FXML private Label clienteLabel;
    @FXML private Label tarifaLabel;

    public void setBodega(Bodega bodega) {
        codigoLabel.setText(bodega.getCodigo());
        tipoLabel.setText(bodega.getTipo());
        descripcionLabel.setText(bodega.getDescripcion());
        superficieLabel.setText(bodega.getSuperficieM2().toPlainString() + " m²");
        detalleLabel.setText(bodega.getDetalleTipo());
        estadoLabel.setText(bodega.getEstado().getNombre());
        clienteLabel.setText(bodega.getCliente() == null ? "Sin asignar" : bodega.getCliente().getNombre());
        tarifaLabel.setText(NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
                .format(bodega.calcularTarifaMensual()));
    }

    @FXML
    private void closeWindow() {
        ((Stage) codigoLabel.getScene().getWindow()).close();
    }
}
