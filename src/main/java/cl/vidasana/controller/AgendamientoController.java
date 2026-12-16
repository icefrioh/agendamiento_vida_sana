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

// Controlador de la pestaña Agendamiento: agendar, editar, cambiar estado y eliminar atenciones.
// Además calcula el precio en vivo mientras se llena el formulario.
public class AgendamientoController {

    // Usa los 3 DAO: pacientes y médicos para los ComboBox, y atenciones para guardar.
    private final PacienteDAO pacienteDAO = FabricaDAO.pacienteDAO();
    private final MedicoDAO medicoDAO = FabricaDAO.medicoDAO();
    private final AtencionDAO atencionDAO = FabricaDAO.atencionDAO();

    // Campos del formulario (conectados por fx:id desde el FXML).
    @FXML private ComboBox<Paciente> cbPaciente;
    @FXML private ComboBox<Medico> cbMedico;
    @FXML private RadioButton rbPediatrica;
    @FXML private RadioButton rbAdulto;
    @FXML private ToggleGroup grupoTipo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private TextField txtMotivo;
    // Cajas con los checks de cada tipo; solo se ve la del tipo elegido.
    @FXML private VBox boxPediatrica;
    @FXML private CheckBox chkControlNinoSano;
    @FXML private CheckBox chkVacuna;
    @FXML private VBox boxAdulto;
    @FXML private CheckBox chkExamen;
    @FXML private CheckBox chkUrgencia;
    // Precio calculado en vivo y su detalle.
    @FXML private Label lblPrecio;
    @FXML private Label lblDetallePrecio;
    @FXML private Button btnAgendar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private ComboBox<EstadoAtencion> cbEstado;
    @FXML private Button btnCambiarEstado;

    // Tabla de atenciones y sus columnas.
    @FXML private TableView<Atencion> tabla;
    @FXML private TableColumn<Atencion, String> colFecha;
    @FXML private TableColumn<Atencion, String> colPaciente;
    @FXML private TableColumn<Atencion, String> colMedico;
    @FXML private TableColumn<Atencion, String> colTipo;
    @FXML private TableColumn<Atencion, String> colDetalle;
    @FXML private TableColumn<Atencion, String> colEstado;
    @FXML private TableColumn<Atencion, String> colPrecio;

    // Texto donde se muestran los mensajes de éxito (verde) o error (rojo).
    @FXML private Label lblMensaje;

    // Atención elegida en la tabla; es null si no hay ninguna seleccionada.
    private Atencion seleccionada;

    // Se ejecuta automáticamente al abrir la pantalla.
    @FXML
    private void initialize() {
        // Llena el ComboBox de estados con el enum (Agendada, Realizada, Cancelada).
        cbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.values()));

        // Le dice a cada columna qué dato de la atención debe mostrar.
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaHora().format(Formato.FECHA_HORA)));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente().getNombre()));
        colMedico.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedico().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getNombre()));
        // El precio no se guarda en la BD: se calcula con calcularPrecio() cada vez.
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.pesos(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay atenciones agendadas."));
        // Listener: al hacer clic en una atención, sus datos pasan al formulario.
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarEnFormulario(actual));

        // Listener del tipo: al elegir Pediátrica o Adulto, muestra sus checks y recalcula.
        grupoTipo.selectedToggleProperty().addListener((obs, anterior, actual) -> {
            actualizarChecksVisibles();
            actualizarPrecio();
        });
        // Listeners del precio en vivo: cualquier cambio en el formulario recalcula el precio.
        cbPaciente.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        cbMedico.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        dpFecha.valueProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        txtHora.textProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        txtMotivo.textProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkControlNinoSano.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkVacuna.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkExamen.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());
        chkUrgencia.selectedProperty().addListener((obs, anterior, actual) -> actualizarPrecio());

        // Protección por si la FabricaDAO todavía no entrega los DAO.
        limpiarFormulario();
        if (pacienteDAO == null || medicoDAO == null || atencionDAO == null) {
            mostrarError("Faltan implementaciones de DAO (revisa FabricaDAO).");
            btnAgendar.setDisable(true);
            return;
        }
        recargar();
    }

    // Vuelve a leer pacientes, médicos y atenciones desde la BD.
    // Es public porque MainController lo llama al entrar a esta pestaña.
    public void recargar() {
        if (pacienteDAO == null || medicoDAO == null || atencionDAO == null) {
            return;
        }
        try {
            // Recuerda lo que estaba elegido para no perderlo al recargar las listas.
            Paciente pacienteElegido = cbPaciente.getValue();
            Medico medicoElegido = cbMedico.getValue();
            cbPaciente.setItems(FXCollections.observableArrayList(pacienteDAO.obtenerTodos()));
            cbMedico.setItems(FXCollections.observableArrayList(medicoDAO.obtenerTodos()));
            // Vuelve a elegir el mismo paciente y médico (si es 0, no había ninguno).
            cbPaciente.setValue(buscarPaciente(pacienteElegido == null ? 0 : pacienteElegido.getId()));
            cbMedico.setValue(buscarMedico(medicoElegido == null ? 0 : medicoElegido.getId()));
            tabla.setItems(FXCollections.observableArrayList(atencionDAO.obtenerTodas()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Botón Agendar: guarda una atención nueva.
    @FXML
    private void onAgendar() {
        try {
            // Al crear la atención, el modelo valida edad, médico y fecha.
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

    // Botón Guardar: actualiza la atención seleccionada.
    @FXML
    private void onGuardar() {
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para editarla.");
            return;
        }
        try {
            Atencion editada = leerFormulario();
            // Mantiene el mismo id y el mismo estado que tenía la atención.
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

    // Botón Cambiar estado: pasa la atención a Agendada, Realizada o Cancelada.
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

    // Botón Eliminar: borra la atención seleccionada.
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

    // Botón Limpiar: deja el formulario vacío y quita la selección.
    @FXML
    private void onLimpiar() {
        tabla.getSelectionModel().clearSelection();
        limpiarFormulario();
        lblMensaje.setText("");
    }

    // Arma una AtencionPediatrica o AtencionAdulto con lo escrito en el formulario.
    // Si falta algo, lanza IllegalArgumentException con el mensaje para la persona.
    private Atencion leerFormulario() {
        if (grupoTipo.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Elige el tipo de atención.");
        }
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Elige la fecha de la atención.");
        }
        // Convierte el texto de la hora (ej: "09:30") a LocalTime.
        LocalTime hora;
        try {
            hora = LocalTime.parse(txtHora.getText().trim(), Formato.HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La hora debe tener el formato HH:mm (por ejemplo 09:30).");
        }
        // Junta la fecha y la hora en un solo dato.
        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);
        // Según el tipo elegido, crea la subclase que corresponde (herencia).
        if (rbPediatrica.isSelected()) {
            return new AtencionPediatrica(cbPaciente.getValue(), cbMedico.getValue(), fechaHora, txtMotivo.getText(),
                    chkControlNinoSano.isSelected(), chkVacuna.isSelected());
        }
        return new AtencionAdulto(cbPaciente.getValue(), cbMedico.getValue(), fechaHora, txtMotivo.getText(),
                chkExamen.isSelected(), chkUrgencia.isSelected());
    }

    // Calcula el precio en vivo con una atención "borrador" que NO se guarda.
    // Si el formulario está incompleto, muestra "—" y lo que falta.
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

    // Muestra solo los checks del tipo elegido y desmarca los del otro tipo.
    private void actualizarChecksVisibles() {
        boolean pediatrica = rbPediatrica.isSelected();
        boolean adulto = rbAdulto.isSelected();
        // setManaged(false) hace que la caja oculta no ocupe espacio en la pantalla.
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

    // Copia los datos de la atención elegida al formulario y activa los botones.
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
        // instanceof revisa de qué subclase es la atención para marcar sus checks.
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

    // Vacía todos los campos, oculta los checks y desactiva los botones.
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

    // Busca en el ComboBox el paciente con ese id (devuelve null si no está).
    private Paciente buscarPaciente(int id) {
        List<Paciente> pacientes = cbPaciente.getItems();
        for (Paciente p : pacientes) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // Busca en el ComboBox el médico con ese id (devuelve null si no está).
    private Medico buscarMedico(int id) {
        List<Medico> medicos = cbMedico.getItems();
        for (Medico m : medicos) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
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
