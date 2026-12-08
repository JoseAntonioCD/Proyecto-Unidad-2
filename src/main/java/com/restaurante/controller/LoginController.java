package com.restaurante.controller;

import com.restaurante.Main;
import com.restaurante.model.DAO.UsuarioDAO;
import com.restaurante.model.entity.Usuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private VBox panelBienvenida;

    @FXML
    private VBox formularioLogin;

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Inicializa la vista de login, ocultando el formulario de login y mostrando el panel de bienvenida.
     */
    @FXML
    private void continuarCliente() {
        try {
            Usuario cliente = usuarioDAO.getByNombreUsuario("invitado");

            if (cliente != null && cliente.getRol().equals("CLIENTE")) {
                Main.mostrarCartaCliente(cliente);
            } else {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setContentText("No se ha encontrado el usuario invitado");
                alerta.showAndWait();
            }

        } catch (SQLException e) {
            e.printStackTrace();

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setContentText("Error de conexión con la base de datos");
            alerta.showAndWait();
        }
    }
    /**
     * Muestra el formulario de login y oculta el panel de bienvenida.
     */
    @FXML
    private void mostrarLogin() {
        panelBienvenida.setVisible(false);
        panelBienvenida.setManaged(false);

        formularioLogin.setVisible(true);
        formularioLogin.setManaged(true);
    }

    /**
     * Vuelve al panel de bienvenida desde el formulario de login, ocultando el formulario y mostrando el panel.
     * También limpia los campos de texto y el mensaje de error.
     */
    @FXML
    private void volverInicio() {
        formularioLogin.setVisible(false);
        formularioLogin.setManaged(false);

        panelBienvenida.setVisible(true);
        panelBienvenida.setManaged(true);

        txtUsuario.clear();
        txtPassword.clear();
        lblMensaje.setText("");
    }

    /**
     * Intenta iniciar sesión con el nombre de usuario y la contraseña proporcionados.
     * Si los campos están vacíos, se muestra un mensaje de error.
     * Si la contraseña es demasiado larga, se muestra un mensaje de error.
     * Si el usuario no existe o la contraseña es incorrecta, se muestra un mensaje de error.
     * Si el usuario tiene permisos, se abre la vista correspondiente según su rol.
     */
    @FXML
    private void iniciarSesion() {

        String nombreUsuario = txtUsuario.getText().trim();
        String password = txtPassword.getText();

        if (nombreUsuario.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("Completa todos los campos");
            return;
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            lblMensaje.setText("Contraseña incorrecta");
            return;
        }

        try {
            Usuario usuario = usuarioDAO.getByNombreUsuario(nombreUsuario);

            if (usuario == null ||
                    !BCrypt.checkpw(password, usuario.getPassword())) {
                lblMensaje.setText("Usuario o contraseña incorrectos");
                return;
            }

            if (usuario.getRol().equals("ADMINISTRADOR")
                    || usuario.getRol().equals("CAMARERO")) {

                Main.mostrarPantallaUsuario(usuario);

            } else {
                lblMensaje.setText("Usuario sin permisos");
            }

        } catch (SQLException e) {
            lblMensaje.setText("Error de conexión con la base de datos");
            e.printStackTrace();

        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Error al comprobar la contraseña");
        }
    }

    /**
     * Abre una nueva vista según el nombre proporcionado.
     * @param nombreVista El nombre del archivo FXML de la vista a abrir.
     */
    private void abrirVista(String nombreVista) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/restaurante/view/" + nombreVista)
            );

            Parent root = loader.load();

            Stage stage = (Stage) panelBienvenida.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setContentText("Error al abrir la pantalla");
            alerta.showAndWait();

            e.printStackTrace();
        }
    }
}
