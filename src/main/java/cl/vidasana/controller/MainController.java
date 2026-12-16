package cl.vidasana.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TabPane;

// Controlador de la ventana principal, que contiene las dos pestañas (Pacientes y Agendamiento).
public class MainController {

    // Las pestañas de la ventana y el controlador de la pestaña de agendamiento.
    // JavaFX los conecta solo gracias a @FXML y al fx:id del FXML.
    @FXML private TabPane pestanas;
    @FXML private AgendamientoController agendamientoController;

    // Se ejecuta automáticamente al abrir la ventana.
    @FXML
    private void initialize() {
        // Listener: cada vez que se cambia de pestaña, revisa cuál quedó seleccionada.
        pestanas.getSelectionModel().selectedIndexProperty().addListener((obs, anterior, actual) -> {
            // La pestaña 1 es Agendamiento (la 0 es Pacientes).
            // Recarga sus listas para que aparezcan los pacientes recién registrados.
            if (actual.intValue() == 1) {
                agendamientoController.recargar();
            }
        });
    }
}