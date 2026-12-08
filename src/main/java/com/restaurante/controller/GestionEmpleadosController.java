package com.restaurante.controller;

import com.restaurante.model.DAO.UsuarioDAO;
import com.restaurante.model.entity.Usuario;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class GestionEmpleadosController {

    @FXML
    private TableView<Usuario> tablaEmpleados;

    @FXML
    private TableColumn<Usuario, Integer> colId;

    @FXML
    private TableColumn<Usuario, String> colNombreUsuario;

    @FXML
    private TableColumn<Usuario, String> colRol;

    @FXML
    private TextField txtNombreUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Inicializa la vista de gestión de empleados, configurando las columnas de la tabla y cargando los datos iniciales.
     * También establece un listener para actualizar los campos de texto cuando se selecciona un empleado en la tabla.
     */
    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNombreUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));

        tablaEmpleados.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        tablaEmpleados.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        txtNombreUsuario.setText(seleccionado.getNombreUsuario());
                        txtPassword.clear();
                    }
                });

        try {
            cargarEmpleados();

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar los empleados", false);
        }
    }

    /**
     * Carga todos los empleados en la tabla.
     * @throws SQLException si ocurre un error al acceder a la base de datos.
     */
    private void cargarEmpleados() throws SQLException {
        tablaEmpleados.getItems().setAll(usuarioDAO.getCamareros());
    }

    /**
     * Crea un nuevo empleado con los datos proporcionados en el formulario.
     * Si los datos son válidos y el empleado se crea correctamente, se recargan los empleados y se limpia el formulario.
     * Si ocurre algún error, se muestra un mensaje de error.
     */
    @FXML
    private void crearEmpleado() {

        Usuario usuario = leerFormulario(null);

        if (usuario == null) {
            return;
        }

        try {
            if (usuarioDAO.saveCamarero(usuario)) {
                cargarEmpleados();
                limpiarCampos();
                mostrarMensaje("Empleado creado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido crear el empleado", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("Ya existe un usuario con ese nombre", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al crear el empleado", false);
        }
    }

    /**
     * Modifica el empleado seleccionado en la tabla con los datos proporcionados en el formulario.
     * Si no hay ningún empleado seleccionado, se muestra un mensaje de error.
     * Si los datos son válidos y el empleado se modifica correctamente, se recargan los empleados y se limpia el formulario.
     * Si ocurre algún error, se muestra un mensaje de error.
     */
    @FXML
    private void modificarEmpleado() {

        Usuario seleccionado = tablaEmpleados.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Selecciona un empleado", false);
            return;
        }

        Usuario usuario = leerFormulario(seleccionado);

        if (usuario == null) {
            return;
        }

        try {
            if (usuarioDAO.updateCamarero(usuario)) {
                cargarEmpleados();
                limpiarCampos();
                mostrarMensaje("Empleado modificado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido modificar el empleado", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("Ya existe un usuario con ese nombre", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar el empleado", false);
        }
    }

    /**
     * Elimina el empleado seleccionado en la tabla.
     * Si no hay ningún empleado seleccionado, se muestra un mensaje de error.
     * Si el empleado se elimina correctamente, se recargan los empleados y se limpia el formulario.
     * Si ocurre algún error, se muestra un mensaje de error.
     */
    @FXML
    private void eliminarEmpleado() {

        Usuario usuario = tablaEmpleados.getSelectionModel().getSelectedItem();

        if (usuario == null) {
            mostrarMensaje("Selecciona un empleado", false);
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar empleado");
        alerta.setHeaderText("¿Quieres eliminar este empleado?");
        alerta.setContentText(usuario.getNombreUsuario());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (usuarioDAO.deleteCamarero(usuario.getIdUsuario())) {
                cargarEmpleados();
                limpiarCampos();
                mostrarMensaje("Empleado eliminado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido eliminar el empleado", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("El empleado tiene registros asociados", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar el empleado", false);
        }
    }

    /**
     * Lee los datos del formulario y crea un objeto Usuario.
     * Si el parámetro seleccionado es null, se crea un nuevo usuario.
     * Si el parámetro seleccionado no es null, se actualiza el usuario existente.
     * Si los datos del formulario no son válidos, se devuelve null.
     *
     * @param seleccionado El usuario seleccionado en la tabla, o null si se va a crear un nuevo usuario.
     * @return Un objeto Usuario con los datos del formulario, o null si los datos no son válidos.
     */
    private Usuario leerFormulario(Usuario seleccionado) {

        String nombreUsuario = txtNombreUsuario.getText().trim();
        String password = txtPassword.getText();

        if (nombreUsuario.isEmpty()) {
            mostrarMensaje("Introduce un nombre de usuario", false);
            return null;
        }

        if (nombreUsuario.length() > 50) {
            mostrarMensaje("El nombre no puede superar los 50 caracteres", false);
            return null;
        }

        if (seleccionado == null && password.isEmpty()) {
            mostrarMensaje("Introduce una contraseña", false);
            return null;
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            mostrarMensaje("La contraseña es demasiado larga", false);
            return null;
        }

        String passwordHash;

        if (password.isEmpty()) {
            passwordHash = seleccionado.getPassword();
        } else {
            passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        }

        Usuario usuario = new Usuario(
                nombreUsuario,
                passwordHash,
                "CAMARERO"
        );

        if (seleccionado != null) {
            usuario.setIdUsuario(seleccionado.getIdUsuario());
        }

        return usuario;
    }


    /**
     * Limpia los campos de texto y el mensaje de la vista.
     */
    @FXML
    private void limpiarCampos() {
        txtNombreUsuario.clear();
        txtPassword.clear();
        tablaEmpleados.getSelectionModel().clearSelection();
        lblMensaje.setText("");
    }

    /**
     * Muestra un mensaje en la vista, indicando si es un mensaje de éxito o de error.
     * @param mensaje El mensaje a mostrar.
     * @param exito true si es un mensaje de éxito, false si es un mensaje de error.
     */
    private void mostrarMensaje(String mensaje, boolean exito) {

        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().removeAll("error", "exito");

        if (exito) {
            lblMensaje.getStyleClass().add("exito");
        } else {
            lblMensaje.getStyleClass().add("error");
        }
    }
}