package com.restaurante.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class PanelAdministradorController {

    @FXML
    private StackPane panelContenido;

    /**
     * Muestra la vista de gestión de productos en el panel de contenido.
     */
    @FXML
    private void mostrarProductos() {
        cargarVista("gestion-productos.fxml");
    }

    /**
     * Muestra la vista de gestión de categorías en el panel de contenido.
     */
    @FXML
    private void mostrarCategorias() {
        cargarVista("gestion-categorias.fxml");
    }

    /**
     * Muestra la vista de gestión de pedidos en el panel de contenido.
     */
    @FXML
    private void mostrarEmpleados() {
        cargarVista("gestion-empleados.fxml");
    }

    /**
     * Muestra la vista de estadísticas en el panel de contenido.
     */
    @FXML
    private void mostrarEstadisticas() {
        cargarVista("estadisticas.fxml");
    }

    /**
     * Carga una vista FXML en el panel de contenido.
     * @param nombreVista El nombre del archivo FXML a cargar.
     */
    private void cargarVista(String nombreVista) {

        URL ruta = getClass().getResource(
                "/com/restaurante/view/" + nombreVista
        );

        if (ruta == null) {
            mostrarError("Esta pantalla todavía no está disponible");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(ruta);
            Parent vista = loader.load();

            panelContenido.getChildren().setAll(vista);

        } catch (IOException e) {
            mostrarError("Error al cargar la pantalla");
            e.printStackTrace();
        }
    }

    /**
     * Cierra la sesión del usuario y vuelve a la pantalla de login.
     */
    @FXML
    private void cerrarSesion() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/restaurante/view/login.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) panelContenido.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.sizeToScene();
            stage.show();

        } catch (IOException e) {
            mostrarError("Error al cerrar sesión");
            e.printStackTrace();
        }
    }

    /**
     * Muestra un mensaje de error en un cuadro de diálogo.
     * @param mensaje El mensaje de error a mostrar.
     */
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
