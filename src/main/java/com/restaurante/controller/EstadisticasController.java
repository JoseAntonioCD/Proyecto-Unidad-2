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

public class EstadisticasController {

    @FXML
    private Label lblTotalProductos;

    @FXML
    private Label lblTotalCategoria;

    @FXML
    private Label lblIngresosCategoria;

    @FXML
    private Label lblUnidadesVendidas;

    @FXML
    private Label lblMensaje;

    @FXML
    private ComboBox<Categoria> comboCategoria;

    @FXML
    private TableView<Producto> tablaMasVendidos;

    @FXML
    private TableColumn<Producto, String> colNombreMasVendidos;

    @FXML
    private TableColumn<Producto, String> colCategoriaMasVendidos;

    @FXML
    private TableView<Producto> tablaNuncaPedidos;

    @FXML
    private TableColumn<Producto, String> colNombreNuncaPedidos;

    @FXML
    private TableColumn<Producto, String> colCategoriaNuncaPedidos;

    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();


    @FXML
    public void initialize() {

        colNombreMasVendidos.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colCategoriaMasVendidos.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getCategoria().getNombre()
                )
        );

        colNombreNuncaPedidos.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colCategoriaNuncaPedidos.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getCategoria().getNombre()
                )
        );

        tablaMasVendidos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        tablaNuncaPedidos.setColumnResizePolicy(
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

        tablaMasVendidos.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    mostrarUnidadesVendidas(seleccionado);
                });

        actualizarEstadisticas();
    }


    @FXML
    private void actualizarEstadisticas() {

        lblMensaje.setText("");
        lblUnidadesVendidas.setText("-");

        try {
            lblTotalProductos.setText(
                    String.valueOf(productoDAO.getTotalProductos())
            );

            tablaMasVendidos.getItems().setAll(
                    productoDAO.getProductosMasVendidos()
            );

            tablaNuncaPedidos.getItems().setAll(
                    productoDAO.getProductosNuncaPedidos()
            );

            comboCategoria.getSelectionModel().clearSelection();

            comboCategoria.getItems().setAll(
                    categoriaDAO.getAll()
            );

            comboCategoria.getSelectionModel().selectFirst();

        } catch (SQLException e) {
            lblMensaje.setText("Error al cargar las estadísticas");
            e.printStackTrace();
        }
    }


    @FXML
    private void mostrarEstadisticasCategoria() {

        Categoria categoria = comboCategoria.getValue();

        if (categoria == null) {
            lblTotalCategoria.setText("-");
            lblIngresosCategoria.setText("-");
            return;
        }

        try {
            int total = categoriaDAO.getTotalProductosPorCategoria(
                    categoria.getIdCategoria()
            );

            double ingresos = categoriaDAO.getIngresosPorCategoria(
                    categoria.getIdCategoria()
            );

            lblTotalCategoria.setText(String.valueOf(total));

            lblIngresosCategoria.setText(
                    String.format("%.2f €", ingresos)
            );

        } catch (SQLException e) {
            lblMensaje.setText("Error al consultar la categoría");
            e.printStackTrace();
        }
    }


    private void mostrarUnidadesVendidas(Producto producto) {

        if (producto == null) {
            lblUnidadesVendidas.setText("-");
            return;
        }

        try {
            int unidades = productoDAO.getUnidadesVendidas(
                    producto.getIdProducto()
            );

            lblUnidadesVendidas.setText(String.valueOf(unidades));

        } catch (SQLException e) {
            lblMensaje.setText("Error al consultar las unidades vendidas");
            e.printStackTrace();
        }
    }
}
