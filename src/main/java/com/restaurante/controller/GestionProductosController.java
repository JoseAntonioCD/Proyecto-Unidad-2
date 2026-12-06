package com.restaurante.controller;

import com.restaurante.model.DAO.CategoriaDAO;
import com.restaurante.model.DAO.ProductoDAO;
import com.restaurante.model.entity.Categoria;
import com.restaurante.model.entity.Producto;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class GestionProductosController {

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private TableColumn<Producto, Integer> colId;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, Double> colPrecio;

    @FXML
    private TableColumn<Producto, String> colCategoria;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private ComboBox<Categoria> comboCategoria;

    @FXML
    private Label lblMensaje;

    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    /**
     * Inicializa la vista de gestión de productos, configurando las columnas de la tabla y cargando los datos iniciales.
     * También establece un listener para actualizar los campos de texto cuando se selecciona un producto en la tabla.
     */
    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        colCategoria.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getCategoria().getNombre()
                )
        );

        tablaProductos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        comboCategoria.setConverter(new StringConverter<Categoria>() {

            @Override
            public String toString(Categoria categoria) {
                if (categoria == null) {
                    return "";
                }

                return categoria.getNombre();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });

        tablaProductos.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        txtNombre.setText(seleccionado.getNombre());
                        txtPrecio.setText(String.valueOf(seleccionado.getPrecio()));
                        comboCategoria.setValue(seleccionado.getCategoria());
                    }
                });

        try {
            cargarCategorias();
            cargarProductos();

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar los datos", false);
        }
    }

    /**
     * Carga todos los productos en la tabla.
     * @throws SQLException si ocurre un error al acceder a la base de datos.
     */
    private void cargarProductos() throws SQLException {
        tablaProductos.getItems().setAll(productoDAO.getAll());
    }

    /**
     * Carga todas las categorías en el ComboBox.
     * @throws SQLException si ocurre un error al acceder a la base de datos.
     */
    private void cargarCategorias() throws SQLException {
        comboCategoria.getItems().setAll(categoriaDAO.getAll());
    }


    @FXML
    private void crearProducto() {

        Producto producto = leerFormulario();

        if (producto == null) {
            return;
        }

        try {
            if (productoDAO.save(producto)) {
                cargarProductos();
                limpiarCampos();
                mostrarMensaje("Producto creado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido crear el producto", false);
            }

        } catch (SQLException e) {
            mostrarMensaje("Error al crear el producto", false);
        }
    }

    /**
     * Modifica el producto seleccionado en la tabla con los datos proporcionados en el formulario.
     * Si no hay ningún producto seleccionado, se muestra un mensaje de error.
     * Si los datos son válidos y el producto se modifica correctamente, se recargan los productos y se limpia el formulario.
     * Si ocurre algún error, se muestra un mensaje de error.
     */
    @FXML
    private void modificarProducto() {

        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Selecciona un producto", false);
            return;
        }

        Producto producto = leerFormulario();

        if (producto == null) {
            return;
        }

        producto.setIdProducto(seleccionado.getIdProducto());

        try {
            if (productoDAO.update(producto)) {
                cargarProductos();
                limpiarCampos();
                mostrarMensaje("Producto modificado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido modificar el producto", false);
            }

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar el producto", false);
        }
    }

    /**
     * Elimina el producto seleccionado en la tabla.
     * Si no hay ningún producto seleccionado, se muestra un mensaje de error.
     * Si el producto se elimina correctamente, se recargan los productos y se limpia el formulario.
     * Si ocurre algún error, se muestra un mensaje de error.
     */
    @FXML
    private void eliminarProducto() {

        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();

        if (producto == null) {
            mostrarMensaje("Selecciona un producto", false);
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar producto");
        alerta.setHeaderText("¿Quieres eliminar este producto?");
        alerta.setContentText(producto.getNombre());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (productoDAO.delete(producto.getIdProducto())) {
                cargarProductos();
                limpiarCampos();
                mostrarMensaje("Producto eliminado correctamente", true);
            } else {
                mostrarMensaje("No se ha podido eliminar el producto", false);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("El producto tiene pedidos asociados", false);

        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar el producto", false);
        }
    }

    /**
     * Lee los datos del formulario y crea un objeto Producto.
     * Si los datos del formulario no son válidos, se devuelve null.
     *
     * @return Un objeto Producto con los datos del formulario, o null si los datos no son válidos.
     */
    private Producto leerFormulario() {

        String nombre = txtNombre.getText().trim();
        String precioTexto = txtPrecio.getText().trim().replace(',', '.');
        Categoria categoria = comboCategoria.getValue();

        if (nombre.isEmpty() || precioTexto.isEmpty() || categoria == null) {
            mostrarMensaje("Completa todos los campos", false);
            return null;
        }

        if (nombre.length() > 100) {
            mostrarMensaje("El nombre no puede superar los 100 caracteres", false);
            return null;
        }

        // Validar el precio según el formato DECIMAL(8,2) de MySQL.
        if (!precioTexto.matches("\\d{1,6}(\\.\\d{1,2})?")) {
            mostrarMensaje("Introduce un precio válido con hasta dos decimales", false);
            return null;
        }

        double precio = Double.parseDouble(precioTexto);

        return new Producto(nombre, precio, categoria);
    }

    /**
     * Limpia los campos de texto y el mensaje de la vista.
     */
    @FXML
    private void limpiarCampos() {

        txtNombre.clear();
        txtPrecio.clear();
        comboCategoria.setValue(null);

        tablaProductos.getSelectionModel().clearSelection();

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