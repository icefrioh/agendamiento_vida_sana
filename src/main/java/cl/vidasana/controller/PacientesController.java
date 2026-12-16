package cl.vidasana.controller;

import cl.vidasana.dao.FabricaDAO;
import cl.vidasana.dao.PacienteDAO;
import cl.vidasana.dao.PersistenciaException;
import cl.vidasana.model.Paciente;
import cl.vidasana.model.Prevision;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

// Controlador de la pestaña Pacientes: registrar, editar, eliminar y listar pacientes.
public class PacientesController {

    // El DAO se pide a la FabricaDAO; el controlador no sabe que por detrás hay MySQL.
    private final PacienteDAO pacienteDAO = FabricaDAO.pacienteDAO();

    // Campos y botones del formulario (conectados por fx:id desde el FXML).
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private DatePicker dpNacimiento;
    @FXML private ComboBox<Prevision> cbPrevision;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    // Tabla de pacientes y sus columnas.
    @FXML private TableView<Paciente> tabla;
    @FXML private TableColumn<Paciente, String> colRut;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colNacimiento;
    @FXML private TableColumn<Paciente, Integer> colEdad;
    @FXML private TableColumn<Paciente, String> colPrevision;
    @FXML private TableColumn<Paciente, String> colTelefono;

    // Texto donde se muestran los mensajes de éxito (verde) o error (rojo).
    @FXML private Label lblMensaje;

    // Paciente elegido en la tabla; es null si no hay ninguno seleccionado.
    private Paciente seleccionado;

    // Se ejecuta automáticamente al abrir la pantalla.
    @FXML
    private void initialize() {
        // Llena el ComboBox con las previsiones del enum (Fonasa, Isapre, Particular).
        cbPrevision.setItems(FXCollections.observableArrayList(Prevision.values()));

        // Le dice a cada columna qué dato del paciente debe mostrar.
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNacimiento.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaNacimiento().format(Formato.FECHA)));
        // La edad no se guarda en la BD: se calcula cada vez desde la fecha de nacimiento.
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularEdad()));
        colPrevision.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrevision().getNombre()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tabla.setPlaceholder(new Label("No hay pacientes registrados."));
        // Listener: al hacer clic en un paciente de la tabla, sus datos pasan al formulario.
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarEnFormulario(actual));

        limpiarFormulario();
        // Protección por si la FabricaDAO todavía no entrega el DAO.
        if (pacienteDAO == null) {
            mostrarError("Falta la implementación de PacienteDAO (revisa FabricaDAO).");
            btnRegistrar.setDisable(true);
            return;
        }
        cargarTabla();
    }

    // Botón Registrar: crea un paciente nuevo.
    @FXML
    private void onRegistrar() {
        try {
            // Al crear el Paciente, el modelo valida los datos (RUT, nombre, etc.).
            Paciente nuevo = leerFormulario();
            // Evita duplicados: revisa si el RUT ya existe en la BD.
            if (pacienteDAO.buscarPorRut(nuevo.getRut()) != null) {
                mostrarError("Ya existe un paciente con el RUT " + nuevo.getRut() + ".");
                return;
            }
            pacienteDAO.insertar(nuevo);
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Paciente " + nuevo.getNombre() + " registrado.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            // IllegalArgumentException = dato inválido; PersistenciaException = error de la BD.
            mostrarError(e.getMessage());
        }
    }

    // Botón Guardar: actualiza el paciente seleccionado.
    @FXML
    private void onGuardar() {
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para editarlo.");
            return;
        }
        try {
            Paciente editado = leerFormulario();
            // Mantiene el mismo id para que la BD sepa qué fila actualizar.
            editado.setId(seleccionado.getId());
            // Si cambió el RUT, revisa que no sea el RUT de OTRO paciente.
            Paciente mismoRut = pacienteDAO.buscarPorRut(editado.getRut());
            if (mismoRut != null && mismoRut.getId() != editado.getId()) {
                mostrarError("Ya existe otro paciente con el RUT " + editado.getRut() + ".");
                return;
            }
            pacienteDAO.actualizar(editado);
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Paciente " + editado.getNombre() + " actualizado.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Botón Eliminar: borra el paciente seleccionado.
    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para eliminarlo.");
            return;
        }
        try {
            // No se permite borrar un paciente que tiene atenciones (lo protege la FK).
            if (pacienteDAO.tieneAtenciones(seleccionado.getId())) {
                mostrarError("No se puede eliminar a " + seleccionado.getNombre() + " porque tiene atenciones registradas.");
                return;
            }
            // Guarda el nombre antes, porque después de limpiar ya no hay seleccionado.
            String nombre = seleccionado.getNombre();
            pacienteDAO.eliminar(seleccionado.getId());
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Paciente " + nombre + " eliminado.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Botón Limpiar: deja el formulario vacío y quita la selección.
    @FXML
    private void onLimpiar() {
        tabla.getSelectionModel().clearSelection();
        limpiarFormulario();
        lblMensaje.setText("");
    }

    // Arma un Paciente con lo escrito en el formulario.
    private Paciente leerFormulario() {
        return new Paciente(
                txtRut.getText(),
                txtNombre.getText(),
                dpNacimiento.getValue(),
                cbPrevision.getValue(),
                txtTelefono.getText());
    }

    // Copia los datos del paciente elegido al formulario y activa Guardar y Eliminar.
    private void mostrarEnFormulario(Paciente paciente) {
        seleccionado = paciente;
        if (paciente == null) {
            btnGuardar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }
        txtRut.setText(paciente.getRut());
        txtNombre.setText(paciente.getNombre());
        dpNacimiento.setValue(paciente.getFechaNacimiento());
        cbPrevision.setValue(paciente.getPrevision());
        txtTelefono.setText(paciente.getTelefono());
        btnGuardar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    // Vacía todos los campos y desactiva Guardar y Eliminar.
    private void limpiarFormulario() {
        seleccionado = null;
        txtRut.clear();
        txtNombre.clear();
        dpNacimiento.setValue(null);
        cbPrevision.setValue(null);
        txtTelefono.clear();
        btnGuardar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    // Pide todos los pacientes al DAO y los muestra en la tabla.
    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(pacienteDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.setItems(FXCollections.observableArrayList());
            mostrarError(e.getMessage());
        }
    }

    // Muestra un mensaje en verde.
    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1b7f3b;");
        lblMensaje.setText(mensaje);
    }

    // Muestra un mensaje en rojo.
    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b3261e;");
        lblMensaje.setText(mensaje);
    }
}