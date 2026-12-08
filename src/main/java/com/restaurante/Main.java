package com.restaurante;

import com.restaurante.controller.CartaClienteController;
import com.restaurante.model.entity.Usuario;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Stage escenarioPrincipal;

    private static final String RUTA_VISTAS =
            "/com/restaurante/view/";

    @Override
    public void start(Stage stage) {

        escenarioPrincipal = stage;

        escenarioPrincipal.setTitle("Restaurante Italiano");
        escenarioPrincipal.setMinWidth(900);
        escenarioPrincipal.setMinHeight(600);

        mostrarLogin();
    }

    /**
     * Muestra la pantalla de bienvenida.
     */
    public static void mostrarLogin() {
        cargarVista("login.fxml");
    }

    /**
     * Abre directamente la carta para los clientes.
     */
    public static void mostrarCartaCliente() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource(
                            RUTA_VISTAS + "carta-cliente.fxml"
                    )
            );

            Parent root = loader.load();

            cambiarEscena(root);

        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo abrir la carta del restaurante.");
            e.printStackTrace();
        }
    }

    /**
     * Abre la carta pasando un usuario cuando existe.
     */
    public static void mostrarCartaCliente(Usuario usuario) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource(
                            RUTA_VISTAS + "carta-cliente.fxml"
                    )
            );

            Parent root = loader.load();

            CartaClienteController controller = loader.getController();
            controller.setCliente(usuario);

            cambiarEscena(root);

        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo abrir la carta del restaurante.");
            e.printStackTrace();
        }
    }

    /**
     * Abre la pantalla correspondiente al personal.
     */
    public static void mostrarPantallaUsuario(Usuario usuario) {

        if (usuario == null || usuario.getRol() == null) {
            mostrarError("No se ha podido identificar al usuario.");
            return;
        }

        switch (usuario.getRol()) {

            case "CAMARERO":
                cargarVista("comandas.fxml");
                break;

            case "ADMINISTRADOR":
                cargarVista("panel-administrador.fxml");
                break;

            default:
                mostrarError("Rol de usuario no válido.");
                break;
        }
    }

    /**
     * Carga una vista FXML.
     */
    private static void cargarVista(String nombreVista) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource(RUTA_VISTAS + nombreVista)
            );

            Parent root = loader.load();

            cambiarEscena(root);

        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo abrir la vista: " + nombreVista);
            e.printStackTrace();
        }
    }

    /**
     * Cambia la escena de la ventana principal.
     */
    private static void cambiarEscena(Parent root) {

        Scene escena = new Scene(root);

        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.centerOnScreen();
        escenarioPrincipal.show();
    }

    private static void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Error en la aplicación");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
