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


    private void cargarCategorias() throws SQLException {
        tablaCategorias.getItems().setAll(categoriaDAO.getAll());
    }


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


    @FXML
    private void limpiarCampos() {
        txtNombre.clear();
        tablaCategorias.getSelectionModel().clearSelection();
        lblMensaje.setText("");
    }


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
