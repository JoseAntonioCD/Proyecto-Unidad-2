package com.restaurante.controller;

import com.restaurante.model.DAO.CategoriaDAO;
import com.restaurante.model.entity.Categoria;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class GestionCategoriasController {

    @FXML
    private TableView<Categoria> tablaCategorias;

    @FXML
    private TableColumn<Categoria, Integer> colId;

    @FXML
    private TableColumn<Categoria, String> colNombre;

    @FXML
    private TextField txtNombre;

    @FXML
    private Label lblMensaje;

    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Inicializa la vista de gestión de categorías, configurando las columnas de la tabla y cargando los datos iniciales.
     * También establece un listener para actualizar los campos de texto cuando se selecciona una categoría en la tabla.
     */
    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("idCategoria"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        tablaCategorias.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {

                    if (seleccionada != null) {
                        txtNombre.setText(seleccionada.getNombre());
                    }
                });

        try {
            cargarCategorias();

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar las categorías", false);
        }
    }


    /**
     * Carga todas las categorías en la tabla.
     * @throws SQLException si ocurre un error al acceder a la base de datos.
     */
    private void cargarCategorias() throws SQLException {
        tablaCategorias.getItems().setAll(categoriaDAO.getAll());
    }

    /**
     * Crea una nueva categoría con el nombre proporcionado en el campo de texto.
     * Si el nombre está vacío o ya existe una categoría con ese nombre, se muestra un mensaje de error.
     * Si la categoría se crea correctamente, se recargan las categorías y se limpia el campo de texto.
     */
    @FXML
    private void crearCategoria() {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            mostrarMensaje("Introduce el nombre de la categoría", false);
            return;
        }

        Categoria categoria = new Categoria(nombre);

        try {
            if (categoriaDAO.save(categoria)) {
                cargarCategorias();
                limpiarCampos();
                mostrarMensaje("Categoría creada correctamente", true);
            } else {
                mostrarMensaje("No se ha podido crear la categoría", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("Ya existe una categoría con ese nombre", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al crear la categoría", false);
        }
    }

    /**
     * Modifica la categoría seleccionada en la tabla con el nuevo nombre proporcionado en el campo de texto.
     * Si no hay ninguna categoría seleccionada, el nombre está vacío o ya existe una categoría con ese nombre,
     * se muestra un mensaje de error. Si la categoría se modifica correctamente, se recargan las categorías y
     * se limpia el campo de texto.
     */
    @FXML
    private void modificarCategoria() {

        Categoria seleccionada = tablaCategorias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje("Selecciona una categoría", false);
            return;
        }

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            mostrarMensaje("Introduce el nombre de la categoría", false);
            return;
        }

        Categoria categoria = new Categoria(
                seleccionada.getIdCategoria(),
                nombre
        );

        try {
            if (categoriaDAO.update(categoria)) {
                cargarCategorias();
                limpiarCampos();
                mostrarMensaje("Categoría modificada correctamente", true);
            } else {
                mostrarMensaje("No se ha podido modificar la categoría", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("Ya existe una categoría con ese nombre", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar la categoría", false);
        }
    }


    /**
     * Elimina la categoría seleccionada en la tabla.
     * Si no hay ninguna categoría seleccionada, se muestra un mensaje de error.
     * Si la categoría se elimina correctamente, se recargan las categorías y se limpia el campo de texto.
     */
    @FXML
    private void eliminarCategoria() {

        Categoria categoria = tablaCategorias.getSelectionModel().getSelectedItem();

        if (categoria == null) {
            mostrarMensaje("Selecciona una categoría", false);
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar categoría");
        alerta.setHeaderText("¿Quieres eliminar esta categoría?");
        alerta.setContentText(categoria.getNombre());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (categoriaDAO.delete(categoria)) {
                cargarCategorias();
                limpiarCampos();
                mostrarMensaje("Categoría eliminada correctamente", true);
            } else {
                mostrarMensaje("No se ha podido eliminar la categoría", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("La categoría tiene productos asociados", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar la categoría", false);
        }
    }

    /**
     * Limpia los campos de texto y el mensaje de la vista.
     */
    @FXML
    private void limpiarCampos() {
        txtNombre.clear();
        tablaCategorias.getSelectionModel().clearSelection();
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
