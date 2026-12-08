package cl.sellos.controller;

import cl.sellos.exception.CodigoDuplicadoException;
import cl.sellos.exception.EntidadInvalidaException;
import cl.sellos.exception.LimiteSolicitudesException;
import cl.sellos.exception.PersistenciaException;
import cl.sellos.exception.ValidacionException;
import cl.sellos.model.Comprador;
import cl.sellos.model.Estado;
import cl.sellos.model.Material;
import cl.sellos.model.OrdenSello;
import cl.sellos.model.SelloAutomatico;
import cl.sellos.model.SelloManual;
import cl.sellos.model.Tamano;
import cl.sellos.model.Tinta;
import cl.sellos.repository.SelloRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Formulario secundario: registra (RF1) o edita (RF4) una solicitud. */
public class FormularioController {
    private static final String MANUAL = "SelloManual";
    private static final String AUTOMATICO = "SelloAutomatico";

    @FXML private Label lblTitulo;
    @FXML private Label lblError;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCaracteres;
    @FXML private ComboBox<Material> cmbMaterial;
    @FXML private ComboBox<Tamano> cmbTamano;
    @FXML private ComboBox<Tinta> cmbTinta;
    @FXML private ComboBox<Comprador> cmbCompradores;
    @FXML private TextField txtCodComprador;
    @FXML private TextField txtNombreComprador;
    @FXML private TextField txtCorreoComprador;
    @FXML private Button btnGuardar;

    private final SelloRepository repositorio;
    private final OrdenSello ordenEditar;   // null = modo registro
    private boolean guardado;

    public FormularioController(SelloRepository repositorio, OrdenSello ordenEditar) {
        this.repositorio = repositorio;
        this.ordenEditar = ordenEditar;
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(MANUAL, AUTOMATICO));
        cmbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cmbMaterial.setItems(FXCollections.observableArrayList(Material.values()));
        cmbTamano.setItems(FXCollections.observableArrayList(Tamano.values()));
        cmbTinta.setItems(FXCollections.observableArrayList(Tinta.values()));

        // RF6: solo se habilitan los campos del tipo elegido
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo(null);

        cmbCompradores.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                mostrarComprador(nuevo);
            }
        });
        cargarCompradores();

        if (ordenEditar == null) {
            prepararRegistro();
        } else {
            prepararEdicion();
        }
    }

    // ------------------------------------------------------------ preparación
    private void prepararRegistro() {
        lblTitulo.setText("Registrar solicitud");
        cmbEstado.setValue(Estado.PENDIENTE);   // toda solicitud nueva inicia en Pendiente
        cmbEstado.setDisable(true);
        try {
            txtCodigo.setText(repositorio.siguienteCodigoOrden());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
        onNuevoComprador();
    }

    private void prepararEdicion() {
        lblTitulo.setText("Editar solicitud " + ordenEditar.getCodigo());
        txtCodigo.setText(ordenEditar.getCodigo());
        txtCodigo.setDisable(true);   // RF4: el código no se puede modificar
        txtDescripcion.setText(ordenEditar.getDescripcion());
        txtCantidad.setText(String.valueOf(ordenEditar.getCantidad()));
        cmbEstado.setValue(ordenEditar.getEstado());

        cmbTipo.setValue(ordenEditar.getTipo());
        if (ordenEditar instanceof SelloManual m) {
            txtCaracteres.setText(String.valueOf(m.getCaracteres()));
            cmbMaterial.setValue(m.getMaterial());
        } else if (ordenEditar instanceof SelloAutomatico a) {
            cmbTamano.setValue(a.getTamano());
            cmbTinta.setValue(a.getTinta());
        }

        cmbCompradores.getItems().stream()
                .filter(c -> c.getCodigo().equals(ordenEditar.getComprador().getCodigo()))
                .findFirst()
                .ifPresentOrElse(cmbCompradores::setValue, () -> mostrarComprador(ordenEditar.getComprador()));
    }

    private void cargarCompradores() {
        try {
            cmbCompradores.setItems(FXCollections.observableArrayList(repositorio.listarCompradores()));
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean manual = MANUAL.equals(tipo);
        boolean automatico = AUTOMATICO.equals(tipo);
        txtCaracteres.setDisable(!manual);
        cmbMaterial.setDisable(!manual);
        cmbTamano.setDisable(!automatico);
        cmbTinta.setDisable(!automatico);
        if (!manual) {
            txtCaracteres.clear();
            cmbMaterial.setValue(null);
        }
        if (!automatico) {
            cmbTamano.setValue(null);
            cmbTinta.setValue(null);
        }
    }

    // ------------------------------------------------------------ comprador
    /** Muestra los datos de un comprador existente (solo lectura). */
    private void mostrarComprador(Comprador c) {
        txtCodComprador.setText(c.getCodigo());
        txtNombreComprador.setText(c.getNombre());
        txtCorreoComprador.setText(c.getCorreo());
        fijarEditableComprador(false);
    }

    @FXML
    private void onNuevoComprador() {
        cmbCompradores.getSelectionModel().clearSelection();
        txtNombreComprador.clear();
        txtCorreoComprador.clear();
        try {
            txtCodComprador.setText(repositorio.siguienteCodigoComprador());
        } catch (PersistenciaException e) {
            txtCodComprador.clear();
            lblError.setText(e.getMessage());
        }
        fijarEditableComprador(true);
    }

    private void fijarEditableComprador(boolean editable) {
        txtCodComprador.setEditable(editable);
        txtNombreComprador.setEditable(editable);
        txtCorreoComprador.setEditable(editable);
    }

    private Comprador obtenerComprador() throws ValidacionException, PersistenciaException {
        Comprador seleccionado = cmbCompradores.getValue();
        if (seleccionado != null) {
            return seleccionado;
        }
        Comprador nuevo = new Comprador(txtCodComprador.getText().trim(), txtNombreComprador.getText().trim(),
                txtCorreoComprador.getText().trim());
        if (repositorio.existeComprador(nuevo.getCodigo())) {
            throw new EntidadInvalidaException("El código " + nuevo.getCodigo()
                    + " ya pertenece a un comprador registrado. Selecciónelo en la lista.");
        }
        return nuevo;
    }

    // ------------------------------------------------------------ guardar / cancelar
    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            OrdenSello orden = construirOrden();
            if (ordenEditar == null) {
                repositorio.registrar(orden);
            } else {
                repositorio.actualizar(orden);
            }
            guardado = true;   // solo tras confirmar la persistencia
            cerrar();
        } catch (LimiteSolicitudesException e) {
            lblError.setText(e.getMessage());
            Dialogos.mostrar(Alert.AlertType.WARNING, "Límite de solicitudes", e.getMessage());
        } catch (CodigoDuplicadoException e) {
            lblError.setText(e.getMessage());
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.mostrar(Alert.AlertType.ERROR, "No se guardó", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();   // no se altera ningún dato
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    /** Lee solo los campos habilitados del tipo elegido (RF6). */
    private OrdenSello construirOrden() throws ValidacionException, PersistenciaException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de sello (SelloManual o SelloAutomatico).");
        }
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String descripcion = txtDescripcion.getText().trim();
        int cantidad = leerEntero(txtCantidad.getText(), "La cantidad de unidades");
        Comprador comprador = obtenerComprador();
        boolean nueva = (ordenEditar == null);

        if (MANUAL.equals(tipo)) {
            int caracteres = leerEntero(txtCaracteres.getText(), "La cantidad de caracteres");
            return nueva
                    ? new SelloManual(codigo, descripcion, cantidad, comprador, caracteres, cmbMaterial.getValue())
                    : new SelloManual(codigo, descripcion, cantidad, cmbEstado.getValue(), comprador,
                            caracteres, cmbMaterial.getValue());
        }
        return nueva
                ? new SelloAutomatico(codigo, descripcion, cantidad, comprador, cmbTamano.getValue(), cmbTinta.getValue())
                : new SelloAutomatico(codigo, descripcion, cantidad, cmbEstado.getValue(), comprador,
                        cmbTamano.getValue(), cmbTinta.getValue());
    }

    private int leerEntero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero.");
        }
    }
}
