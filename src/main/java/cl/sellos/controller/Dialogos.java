package cl.sellos.controller;

import cl.sellos.Main;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Diálogos con la misma hoja CSS de la aplicación (RF7). */
final class Dialogos {
    private Dialogos() {
    }

    static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.getDialogPane().getStylesheets().add(Main.css());
        alerta.showAndWait();
    }

    static boolean confirmar(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.getDialogPane().getStylesheets().add(Main.css());
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
