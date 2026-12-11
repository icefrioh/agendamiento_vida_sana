package cl.vidasana.controller;

import cl.vidasana.dao.AtencionDAO;
import cl.vidasana.dao.FabricaDAO;
import cl.vidasana.dao.MedicoDAO;
import cl.vidasana.dao.PacienteDAO;
import cl.vidasana.dao.PersistenciaException;
import cl.vidasana.model.Atencion;
import cl.vidasana.model.AtencionAdulto;
import cl.vidasana.model.AtencionPediatrica;
import cl.vidasana.model.EstadoAtencion;
import cl.vidasana.model.Medico;
import cl.vidasana.model.Paciente;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AgendamientoController {

    private final PacienteDAO pacienteDAO = FabricaDAO.pacienteDAO();
    private final MedicoDAO medicoDAO = FabricaDAO.medicoDAO();
    private final AtencionDAO atencionDAO = FabricaDAO.atencionDAO();

    @FXML private ComboBox<Paciente> cbPaciente;
    @FXML private ComboBox<Medico> cbMedico;
    @FXML private RadioButton rbPediatrica;
    @FXML private RadioButton rbAdulto;
    @FXML private ToggleGroup grupoTipo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private TextField txtMotivo;
    @FXML private VBox boxPediatrica;
    @FXML private CheckBox chkControlNinoSano;
    @FXML private CheckBox chkVacuna;
    @FXML private VBox boxAdulto;
    @FXML private CheckBox chkExamen;
    @FXML private CheckBox chkUrgencia;
    @FXML private Label lblPrecio;
    @FXML private Label lblDetallePrecio;
    @FXML private Button btnAgendar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private ComboBox<EstadoAtencion> cbEstado;
    @FXML private Button btnCambiarEstado;

    @FXML private TableView<Atencion> tabla;
    @FXML private TableColumn<Atencion, String> colFecha;
    @FXML private TableColumn<Atencion, String> colPaciente;
    @FXML private TableColumn<Atencion, String> colMedico;
    @FXML private TableColumn<Atencion, String> colTipo;
    @FXML private TableColumn<Atencion, String> colDetalle;
    @FXML private TableColumn<Atencion, String> colEstado;
    @FXML private TableColumn<Atencion, String> colPrecio;

    @FXML private Label lblMensaje;

    private Atencion seleccionada;

    @FXML
    private void initialize() {
        cbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.values()));

        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaHora().format(Formato.FECHA_HORA)));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente().getNombre()));
        colMedico.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedico().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getNombre()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.pesos(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay atenciones agendadas."));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarEnFormulario(actual));

        grupoTipo.selectedToggleProperty().addListener((obs, anterior, actual) -> {
            actualizarChecksVisibles();
            actualizarPrecio();
        });
        cbPaciente.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        cbMedico.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        dpFecha.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        txtHora.textProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        txtMotivo.textProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkControlNinoSano.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkVacuna.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkExamen.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkUrgencia.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());

        limpiarFormulario();
        if (pacienteDAO == null || medicoDAO == null || atencionDAO == null) {
            mostrarError("Faltan implementaciones de DAO (revisa FabricaDAO).");
            btnAgendar.setDisable(true);
            return;
        }
        recargar();
    }

    public void recargar() {
        if (pacienteDAO == null || medicoDAO == null || atencionDAO == null) {
            return;
        }
        try {
            Paciente pacienteElegido = cbPaciente.getValue();
            Medico medicoElegido = cbMedico.getValue();
            cbPaciente.setItems(FXCollections.observableArrayList(pacienteDAO.obtenerTodos()));
            cbMedico.setItems(FXCollections.observableArrayList(medicoDAO.obtenerTodos()));
            cbPaciente.setValue(buscarPaciente(pacienteElegido == null ? 0 : pacienteElegido.getId()));
            cbMedico.setValue(buscarMedico(medicoElegido == null ? 0 : medicoElegido.getId()));
            tabla.setItems(FXCollections.observableArrayList(atencionDAO.obtenerTodas()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAgendar() {
        try {
            Atencion nueva = leerFormulario();
            atencionDAO.insertar(nueva);
            recargar();
            limpiarFormulario();
            mostrarExito("Atención agendada para " + nueva.getPaciente().getNombre()
                    + " por " + Formato.pesos(nueva.calcularPrecio()) + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para editarla.");
            return;
        }
        try {
            Atencion editada = leerFormulario();
            editada.setId(seleccionada.getId());
            editada.setEstado(seleccionada.getEstado());
            atencionDAO.actualizar(editada);
            recargar();
            limpiarFormulario();
            mostrarExito("Atención actualizada. Nuevo precio: " + Formato.pesos(editada.calcularPrecio()) + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCambiarEstado() {
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para cambiar su estado.");
            return;
        }
        EstadoAtencion nuevoEstado = cbEstado.getValue();
        if (nuevoEstado == null) {
            mostrarError("Elige el nuevo estado.");
            return;
        }
        try {
            atencionDAO.cambiarEstado(seleccionada.getId(), nuevoEstado);
            recargar();
            limpiarFormulario();
            mostrarExito("Estado cambiado a " + nuevoEstado.getNombre() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para eliminarla.");
            return;
        }
        try {
            atencionDAO.eliminar(seleccionada.getId());
            recargar();
            limpiarFormulario();
            mostrarExito("Atención eliminada.");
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

    private Atencion leerFormulario() {
        if (grupoTipo.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Elige el tipo de atención.");
        }
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Elige la fecha de la atención.");
        }
        LocalTime hora;
        try {
            hora = LocalTime.parse(txtHora.getText().trim(), Formato.HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La hora debe tener el formato HH:mm (por ejemplo 09:30).");
        }
        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);
        if (rbPediatrica.isSelected()) {
            return new AtencionPediatrica(cbPaciente.getValue(), cbMedico.getValue(), fechaHora, txtMotivo.getText(),
                    chkControlNinoSano.isSelected(), chkVacuna.isSelected());
        }
        return new AtencionAdulto(cbPaciente.getValue(), cbMedico.getValue(), fechaHora, txtMotivo.getText(),
                chkExamen.isSelected(), chkUrgencia.isSelected());
    }

    private void actualizarPrecio() {
        try {
            Atencion borrador = leerFormulario();
            lblPrecio.setText(Formato.pesos(borrador.calcularPrecio()));
            lblDetallePrecio.setText("Previsión: " + borrador.getPaciente().getPrevision().getNombre());
        } catch (IllegalArgumentException e) {
            lblPrecio.setText("—");
            lblDetallePrecio.setText(e.getMessage());
        }
    }

    private void actualizarChecksVisibles() {
        boolean pediatrica = rbPediatrica.isSelected();
        boolean adulto = rbAdulto.isSelected();
        boxPediatrica.setVisible(pediatrica);
        boxPediatrica.setManaged(pediatrica);
        boxAdulto.setVisible(adulto);
        boxAdulto.setManaged(adulto);
        if (!pediatrica) {
            chkControlNinoSano.setSelected(false);
            chkVacuna.setSelected(false);
        }
        if (!adulto) {
            chkExamen.setSelected(false);
            chkUrgencia.setSelected(false);
        }
    }

    private void mostrarEnFormulario(Atencion atencion) {
        seleccionada = atencion;
        boolean haySeleccion = atencion != null;
        btnGuardar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        btnCambiarEstado.setDisable(!haySeleccion);
        if (!haySeleccion) {
            return;
        }
        cbPaciente.setValue(buscarPaciente(atencion.getPaciente().getId()));
        cbMedico.setValue(buscarMedico(atencion.getMedico().getId()));
        dpFecha.setValue(atencion.getFechaHora().toLocalDate());
        txtHora.setText(atencion.getFechaHora().toLocalTime().format(Formato.HORA));
        txtMotivo.setText(atencion.getMotivo());
        cbEstado.setValue(atencion.getEstado());
        if (atencion instanceof AtencionPediatrica pediatrica) {
            rbPediatrica.setSelected(true);
            chkControlNinoSano.setSelected(pediatrica.isControlNinoSano());
            chkVacuna.setSelected(pediatrica.isRequiereVacuna());
        } else if (atencion instanceof AtencionAdulto adulto) {
            rbAdulto.setSelected(true);
            chkExamen.setSelected(adulto.isRequiereExamen());
            chkUrgencia.setSelected(adulto.isUrgencia());
        }
    }

    private void limpiarFormulario() {
        seleccionada = null;
        cbPaciente.setValue(null);
        cbMedico.setValue(null);
        grupoTipo.selectToggle(null);
        dpFecha.setValue(null);
        txtHora.clear();
        txtMotivo.clear();
        cbEstado.setValue(null);
        actualizarChecksVisibles();
        btnGuardar.setDisable(true);
        btnEliminar.setDisable(true);
        btnCambiarEstado.setDisable(true);
        lblPrecio.setText("—");
        lblDetallePrecio.setText("Completa el formulario para calcular el precio.");
    }

    private Paciente buscarPaciente(int id) {
        List<Paciente> pacientes = cbPaciente.getItems();
        for (Paciente p : pacientes) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private Medico buscarMedico(int id) {
        List<Medico> medicos = cbMedico.getItems();
        for (Medico m : medicos) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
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
