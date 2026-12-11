package cl.vidasana.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TabPane;

public class MainController {

    @FXML private TabPane pestanas;
    @FXML private AgendamientoController agendamientoController;

    @FXML
    private void initialize() {
        pestanas.getSelectionModel().selectedIndexProperty().addListener((obs, anterior, actual) -> {
            if (actual.intValue() == 1) {
                agendamientoController.recargar();
            }
        });
    }
}
