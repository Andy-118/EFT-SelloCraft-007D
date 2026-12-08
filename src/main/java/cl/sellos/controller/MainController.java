package cl.sellos.controller;

import cl.sellos.Main;
import cl.sellos.exception.PersistenciaException;
import cl.sellos.model.OrdenSello;
import cl.sellos.repository.SelloRepository;
import cl.sellos.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {
    private static final String[] ESTILOS_FILA = {"fila-pendiente", "fila-proceso", "fila-finalizada"};

    @FXML private TableView<OrdenSello> tablaSolicitudes;
    @FXML private TableColumn<OrdenSello, String> colCodigo;
    @FXML private TableColumn<OrdenSello, String> colTipo;
    @FXML private TableColumn<OrdenSello, String> colEntidad;
    @FXML private TableColumn<OrdenSello, String> colEstado;
    @FXML private TableColumn<OrdenSello, String> colValor;
    @FXML private TextField txtBuscar;
    @FXML private Label lblInfo;

    private final SelloRepository repositorio;
    private final ObservableList<OrdenSello> solicitudes = FXCollections.observableArrayList();

    public MainController(SelloRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        // RF2: columnas sobre una ObservableList
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colEntidad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getComprador().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().toString()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(Formato.pesos(d.getValue().calcularValor())));
        colValor.getStyleClass().add("columna-derecha");
        tablaSolicitudes.setItems(solicitudes);
        configurarEstiloPorEstado();

        // RF3: búsqueda en tiempo real, sin botón; al limpiar vuelven todos los registros
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> refrescar());

        refrescar();
    }

    /** I2: estilo distinto para cada estado en las filas. */
    private void configurarEstiloPorEstado() {
        tablaSolicitudes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenSello item, boolean vacio) {
                super.updateItem(item, vacio);
                getStyleClass().removeAll(ESTILOS_FILA);
                if (!vacio && item != null) {
                    getStyleClass().add(switch (item.getEstado()) {
                        case PENDIENTE -> "fila-pendiente";
                        case EN_PROCESO -> "fila-proceso";
                        case FINALIZADA -> "fila-finalizada";
                    });
                }
            }
        });
    }

    /** Recarga la tabla desde la base de datos respetando el filtro actual. */
    private void refrescar() {
        try {
            solicitudes.setAll(repositorio.buscar(txtBuscar.getText()));
            lblInfo.setText("Solicitudes mostradas: " + solicitudes.size());
        } catch (PersistenciaException e) {
            lblInfo.setText("Sin conexión con la base de datos.");
            Dialogos.mostrar(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    // ------------------------------------------------------------ acciones
    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenSello seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Dialogos.mostrar(Alert.AlertType.INFORMATION, "Editar", "Seleccione una solicitud de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenSello seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Dialogos.mostrar(Alert.AlertType.INFORMATION, "Eliminar", "Seleccione una solicitud de la tabla para eliminarla.");
            return;
        }
        if (!Dialogos.confirmar("Confirmar eliminación",
                "¿Desea eliminar la solicitud " + seleccionada.getCodigo() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada.getCodigo());   // la tabla se actualiza solo si la BD confirmó
            refrescar();
            lblInfo.setText("Solicitud " + seleccionada.getCodigo() + " eliminada. " + lblInfo.getText());
        } catch (PersistenciaException e) {
            Dialogos.mostrar(Alert.AlertType.ERROR, "No se eliminó", e.getMessage());
        }
    }

    @FXML
    private void onResumen() {
        OrdenSello seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Dialogos.mostrar(Alert.AlertType.INFORMATION, "Resumen", "Seleccione una solicitud para ver su resumen.");
            return;
        }
        Dialogos.mostrar(Alert.AlertType.INFORMATION, "Resumen de la solicitud", seleccionada.obtenerResumen());
    }

    // ------------------------------------------------------------ navegación
    /** RF1 / RF4: vista secundaria modal. Si recibe una solicitud, abre en modo edición. */
    private void abrirFormulario(OrdenSello aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/formulario.fxml"));
            FormularioController controlador = new FormularioController(repositorio, aEditar);
            loader.setControllerFactory(tipo -> controlador);   // transferencia de datos entre controladores

            Stage ventana = new Stage();
            Scene escena = new Scene(loader.load());
            escena.getStylesheets().add(Main.css());
            ventana.setScene(escena);
            ventana.setTitle(aEditar == null ? "Registrar solicitud" : "Editar solicitud " + aEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaSolicitudes.getScene().getWindow());
            ventana.setResizable(false);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                refrescar();   // vuelve a la vista principal actualizada
                lblInfo.setText(lblInfo.getText() + "  (cambios guardados)");
            }
        } catch (IOException e) {
            Dialogos.mostrar(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
