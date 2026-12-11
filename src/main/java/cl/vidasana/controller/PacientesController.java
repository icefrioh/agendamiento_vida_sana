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

public class PacientesController {

    private final PacienteDAO pacienteDAO = FabricaDAO.pacienteDAO();

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private DatePicker dpNacimiento;
    @FXML private ComboBox<Prevision> cbPrevision;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Paciente> tabla;
    @FXML private TableColumn<Paciente, String> colRut;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colNacimiento;
    @FXML private TableColumn<Paciente, Integer> colEdad;
    @FXML private TableColumn<Paciente, String> colPrevision;
    @FXML private TableColumn<Paciente, String> colTelefono;

    @FXML private Label lblMensaje;

    private Paciente seleccionado;

    @FXML
    private void initialize() {
        cbPrevision.setItems(FXCollections.observableArrayList(Prevision.values()));

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNacimiento.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaNacimiento().format(Formato.FECHA)));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularEdad()));
        colPrevision.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrevision().getNombre()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tabla.setPlaceholder(new Label("No hay pacientes registrados."));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarEnFormulario(actual));

        limpiarFormulario();
        if (pacienteDAO == null) {
            mostrarError("Falta la implementación de PacienteDAO (revisa FabricaDAO).");
            btnRegistrar.setDisable(true);
            return;
        }
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        try {
            Paciente nuevo = leerFormulario();
            if (pacienteDAO.buscarPorRut(nuevo.getRut()) != null) {
                mostrarError("Ya existe un paciente con el RUT " + nuevo.getRut() + ".");
                return;
            }
            pacienteDAO.insertar(nuevo);
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Paciente " + nuevo.getNombre() + " registrado.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para editarlo.");
            return;
        }
        try {
            Paciente editado = leerFormulario();
            editado.setId(seleccionado.getId());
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

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para eliminarlo.");
            return;
        }
        try {
            if (pacienteDAO.tieneAtenciones(seleccionado.getId())) {
                mostrarError("No se puede eliminar a " + seleccionado.getNombre() + " porque tiene atenciones registradas.");
                return;
            }
            String nombre = seleccionado.getNombre();
            pacienteDAO.eliminar(seleccionado.getId());
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Paciente " + nombre + " eliminado.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        tabla.getSelectionModel().clearSelection();
        limpiarFormulario();
        lblMensaje.setText("");
    }

    private Paciente leerFormulario() {
        return new Paciente(
                txtRut.getText(),
                txtNombre.getText(),
                dpNacimiento.getValue(),
                cbPrevision.getValue(),
                txtTelefono.getText());
    }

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

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(pacienteDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.setItems(FXCollections.observableArrayList());
            mostrarError(e.getMessage());
        }
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1b7f3b;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b3261e;");
        lblMensaje.setText(mensaje);
    }
}
