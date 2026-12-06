package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.model.OrdenRecuperacion;
import org.example.model.RecuperacionDisco;
import org.example.repository.Repository;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PrincipalController {
    @FXML private TextField campoBusqueda;
    @FXML private ComboBox<String> filtroTipo;
    @FXML private TableView<OrdenRecuperacion> tablaOrdenes;
    @FXML private TableColumn<OrdenRecuperacion, String> columnaCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> columnaTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> columnaSolicitante;
    @FXML private TableColumn<OrdenRecuperacion, String> columnaEstado;
    @FXML private TableColumn<OrdenRecuperacion, Integer> columnaValor;

    private final ObservableList<OrdenRecuperacion> ordenesVisibles = FXCollections.observableArrayList();
    private List<OrdenRecuperacion> ordenes = new ArrayList<>();
    private Repository repository;

    @FXML
    private void initialize() {
        NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        columnaCodigo.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getCodigo()));
        columnaTipo.setCellValueFactory(fila -> new ReadOnlyStringWrapper(tipoDe(fila.getValue())));
        columnaSolicitante.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getSolicitante().getNombre()));
        columnaEstado.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getEstado()));
        columnaValor.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().calcularValor()));
        columnaValor.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer valor, boolean vacia) {
                super.updateItem(valor, vacia);
                if (vacia || valor == null) {
                    setText(null);
                } else {
                    setText(moneda.format(valor));
                }
            }
        });
        tablaOrdenes.setItems(ordenesVisibles);
        filtroTipo.getItems().setAll("Todos", "RecuperacionDisco", "RecuperacionMemoria");
        filtroTipo.setValue("Todos");
        campoBusqueda.textProperty().addListener((observable, anterior, actual) -> aplicarFiltros());
        filtroTipo.valueProperty().addListener((observable, anterior, actual) -> aplicarFiltros());
    }

    public void cargarOrdenes(Repository repository) {
        this.repository = repository;
        actualizarTabla("No se pudieron cargar las órdenes.");
    }

    private void actualizarTabla(String mensajeError) {
        try {
            ordenes = repository.listarOrdenes();
            aplicarFiltros();
        } catch (SQLException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de persistencia", mensajeError + "\n" + error.getMessage());
        }
    }

    private void aplicarFiltros() {
        if (repository == null) {
            return;
        }
        String tipo = filtroTipo.getValue();
        List<OrdenRecuperacion> visibles = new ArrayList<>();
        for (OrdenRecuperacion orden : repository.buscarOrdenes(ordenes, campoBusqueda.getText())) {
            if ("Todos".equals(tipo) || tipoDe(orden).equals(tipo)) {
                visibles.add(orden);
            }
        }
        ordenesVisibles.setAll(visibles);
        tablaOrdenes.sort();
    }

    private String tipoDe(OrdenRecuperacion orden) {
        if (orden instanceof RecuperacionDisco) {
            return "RecuperacionDisco";
        }
        return "RecuperacionMemoria";
    }

    @FXML
    private void registrar() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        OrdenRecuperacion orden = obtenerSeleccion();
        if (orden != null) {
            abrirFormulario(orden);
        }
    }

    private void abrirFormulario(OrdenRecuperacion orden) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/org/example/vista/formulario.fxml"));
            Scene escena = new Scene(cargador.load());
            FormularioController controlador = cargador.getController();
            controlador.preparar(repository, orden);

            Stage ventana = new Stage();
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(orden == null ? "Registrar orden" : "Editar orden");
            ventana.setScene(escena);
            ventana.setMinWidth(540);
            ventana.setMinHeight(430);
            ventana.showAndWait();

            if (controlador.seGuardo()) {
                actualizarTabla("Se guardó la orden, pero no se pudo volver a cargar la tabla.");
            }
        } catch (IOException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir el formulario", error.getMessage());
        } catch (SQLException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudieron cargar los solicitantes", error.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        OrdenRecuperacion orden = obtenerSeleccion();
        if (orden == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la orden " + orden.getCodigo() + "?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.initOwner(tablaOrdenes.getScene().getWindow());
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminarOrden(orden.getCodigo());
            actualizarTabla("Se eliminó la orden, pero no se pudo volver a cargar la tabla.");
        } catch (IllegalArgumentException error) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo eliminar", error.getMessage());
        } catch (SQLException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", error.getMessage());
        }
    }

    private OrdenRecuperacion obtenerSeleccion() {
        OrdenRecuperacion orden = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una orden", "Seleccione una fila de la tabla.");
        }
        return orden;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.initOwner(tablaOrdenes.getScene().getWindow());
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
