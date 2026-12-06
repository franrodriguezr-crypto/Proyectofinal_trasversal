package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.example.model.OrdenRecuperacion;
import org.example.model.RecuperacionDisco;
import org.example.model.RecuperacionMemoria;
import org.example.model.Solicitante;
import org.example.repository.Repository;

import java.sql.SQLException;
import java.util.List;

public class FormularioController {
    @FXML private Label tituloFormulario;
    @FXML private TextField campoCodigo;
    @FXML private TextArea campoDescripcion;
    @FXML private TextField campoCantidad;
    @FXML private ComboBox<String> comboEstado;
    @FXML private ComboBox<String> comboTipo;
    @FXML private ComboBox<String> comboSolicitante;
    @FXML private GridPane datosSolicitanteNuevo;
    @FXML private TextField campoCodigoSolicitante;
    @FXML private TextField campoNombre;
    @FXML private TextField campoCorreo;
    @FXML private GridPane datosDisco;
    @FXML private TextField campoGigabytes;
    @FXML private ComboBox<String> comboPrioridad;
    @FXML private GridPane datosMemoria;
    @FXML private ComboBox<String> comboMedio;
    @FXML private ComboBox<String> comboEntrega;

    private Repository repository;
    private List<Solicitante> solicitantes;
    private boolean edicion;
    private boolean guardado;

    @FXML
    private void initialize() {
        comboEstado.getItems().setAll("Pendiente", "En proceso", "Finalizada");
        comboEstado.setValue("Pendiente");
        comboEstado.setDisable(true);
        comboTipo.getItems().setAll("RecuperacionDisco", "RecuperacionMemoria");
        comboPrioridad.getItems().setAll("Normal", "Urgente");
        comboMedio.getItems().setAll("USB", "SD");
        comboEntrega.getItems().setAll("Digital", "Copia física");
        actualizarCamposTipo();
        actualizarCamposSolicitante();
    }

    public void preparar(Repository repository, OrdenRecuperacion orden) throws SQLException {
        this.repository = repository;
        solicitantes = repository.listarSolicitantes();
        comboSolicitante.getItems().add("Registrar solicitante nuevo");
        for (Solicitante solicitante : solicitantes) {
            comboSolicitante.getItems().add(solicitante.getNombre() + " (" + solicitante.getCodigo() + ")");
        }

        edicion = orden != null;
        if (edicion) {
            cargarOrden(orden);
        } else if (solicitantes.isEmpty()) {
            comboSolicitante.getSelectionModel().selectFirst();
        }
        actualizarCamposTipo();
        actualizarCamposSolicitante();
    }

    private void cargarOrden(OrdenRecuperacion orden) {
        tituloFormulario.setText("Editar orden");
        campoCodigo.setText(orden.getCodigo());
        campoCodigo.setEditable(false);
        campoDescripcion.setText(orden.getDescripcion());
        campoCantidad.setText(String.valueOf(orden.getCantidadEquipos()));
        comboEstado.setValue(orden.getEstado());
        comboEstado.setDisable(false);

        for (int i = 0; i < solicitantes.size(); i++) {
            if (solicitantes.get(i).getCodigo().equals(orden.getSolicitante().getCodigo())) {
                comboSolicitante.getSelectionModel().select(i + 1);
                break;
            }
        }

        if (orden instanceof RecuperacionDisco disco) {
            comboTipo.setValue("RecuperacionDisco");
            campoGigabytes.setText(String.valueOf(disco.getGigabytes()));
            comboPrioridad.setValue(disco.getPrioridad());
        } else if (orden instanceof RecuperacionMemoria memoria) {
            comboTipo.setValue("RecuperacionMemoria");
            comboMedio.setValue(memoria.getMedio());
            comboEntrega.setValue(memoria.getEntrega());
        }
    }

    @FXML
    private void actualizarCamposTipo() {
        String tipo = comboTipo.getValue();
        mostrarCampos(datosDisco, "RecuperacionDisco".equals(tipo));
        mostrarCampos(datosMemoria, "RecuperacionMemoria".equals(tipo));
    }

    @FXML
    private void actualizarCamposSolicitante() {
        mostrarCampos(datosSolicitanteNuevo, comboSolicitante.getSelectionModel().getSelectedIndex() == 0);
    }

    private void mostrarCampos(GridPane campos, boolean mostrar) {
        campos.setDisable(!mostrar);
        campos.setVisible(mostrar);
        campos.setManaged(mostrar);
    }

    @FXML
    private void guardar() {
        try {
            int indice = comboSolicitante.getSelectionModel().getSelectedIndex();
            if (indice < 0) {
                throw new IllegalArgumentException("Seleccione un solicitante o elija registrar uno nuevo.");
            }
            boolean solicitanteNuevo = indice == 0;
            Solicitante solicitante;
            if (solicitanteNuevo) {
                solicitante = new Solicitante(campoCodigoSolicitante.getText().strip(),
                        campoNombre.getText().strip(), campoCorreo.getText().strip());
            } else {
                solicitante = solicitantes.get(indice - 1);
            }

            // Se construye una orden aparte para conservar la original si se cancela o falla el guardado.
            OrdenRecuperacion orden = crearOrden(solicitante);
            if (edicion) {
                repository.actualizarOrden(orden, solicitanteNuevo);
            } else {
                repository.registrarOrden(orden, solicitanteNuevo);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException error) {
            mostrarAlerta(Alert.AlertType.WARNING, "Revise los datos de la orden", error.getMessage());
        } catch (SQLException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar la orden", error.getMessage());
        }
    }

    private OrdenRecuperacion crearOrden(Solicitante solicitante) {
        String codigo = campoCodigo.getText().strip();
        String descripcion = campoDescripcion.getText().strip();
        int cantidad = leerEntero(campoCantidad, "la cantidad de equipos");
        String estado = comboEstado.getValue();
        String tipo = comboTipo.getValue();

        if ("RecuperacionDisco".equals(tipo)) {
            int gigabytes = leerEntero(campoGigabytes, "los gigabytes");
            return new RecuperacionDisco(codigo, descripcion, cantidad, estado, solicitante,
                    gigabytes, comboPrioridad.getValue());
        }
        if ("RecuperacionMemoria".equals(tipo)) {
            return new RecuperacionMemoria(codigo, descripcion, cantidad, estado, solicitante,
                    comboMedio.getValue(), comboEntrega.getValue());
        }
        throw new IllegalArgumentException("Seleccione un tipo de recuperación.");
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().strip());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingrese un número entero para " + nombre + ".", error);
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) campoCodigo.getScene().getWindow();
        ventana.close();
    }

    public boolean seGuardo() {
        return guardado;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.initOwner(campoCodigo.getScene().getWindow());
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
