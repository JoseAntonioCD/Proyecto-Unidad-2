package com.restaurante.controller;

import com.restaurante.Main;
import com.restaurante.model.DAO.PedidoDAO;
import com.restaurante.model.DAO.DetallePedidoDAO;

import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.DetallePedido;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComandasController {

    private final PedidoDAO pedidoDAO;
    private final DetallePedidoDAO detallePedidoDAO;

    private List<Pedido> comandasPendientes;
    private List<DetallePedido> lineasComanda;

    private Pedido comandaSeleccionada;

    // Componentes FXML
    @FXML private TableView<Pedido> tablaComandas;
    @FXML private TableColumn<Pedido, Number> colIdPedido;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colFecha;
    @FXML private TableColumn<Pedido, String> colEstado;

    @FXML private TableView<DetallePedido> tablaLineas;
    @FXML private TableColumn<DetallePedido, String> colProducto;
    @FXML private TableColumn<DetallePedido, Number> colCantidad;
    @FXML private TableColumn<DetallePedido, Number> colPrecioUnitario;
    @FXML private TableColumn<DetallePedido, Number> colSubtotal;

    @FXML private Label lblPedidoSeleccionado;

    public ComandasController() {

        this.pedidoDAO = new PedidoDAO();
        this.detallePedidoDAO = new DetallePedidoDAO();

        this.comandasPendientes = new ArrayList<>();
        this.lineasComanda = new ArrayList<>();
    }

    @FXML
    public void initialize() {

        configurarTablaComandas();
        configurarTablaLineas();

        cargarComandasPendientes();
    }

    // Configuración de la tabla de pedidos.
    private void configurarTablaComandas() {

        colIdPedido.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCliente() != null
                                ? cell.getValue().getCliente().getNombreUsuario()
                                : "Sin cliente"
                )
        );

        colFecha.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.valueOf(cell.getValue().getFecha())
                )
        );

        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado")
        );
    }

    // Configuración de la tabla de líneas.
    private void configurarTablaLineas() {

        colProducto.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getProducto().getNombre()
                )
        );

        colCantidad.setCellValueFactory(
                new PropertyValueFactory<>("cantidad")
        );

        colPrecioUnitario.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getPrecioUnitario()
                )
        );

        colSubtotal.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getSubtotal()
                )
        );
    }

    // Carga todos los pedidos pendientes.
    @FXML
    public void cargarComandasPendientes() {

        try {

            comandasPendientes = pedidoDAO.obtenerPendientes();

            tablaComandas.setItems(
                    FXCollections.observableArrayList(
                            comandasPendientes
                    )
            );

            tablaLineas.getItems().clear();

            comandaSeleccionada = null;

            lblPedidoSeleccionado.setText(
                    "Selecciona un pedido"
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudieron cargar las comandas: "
                            + e.getMessage()
            );
        }
    }

    // Devuelve las comandas pendientes.
    public List<Pedido> getComandasPendientes() {
        return comandasPendientes;
    }

    // Selecciona una comanda y carga sus líneas.
    public void seleccionarComanda(Pedido pedido)
            throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "La comanda seleccionada no puede ser null"
            );
        }

        comandaSeleccionada = pedido;

        lineasComanda = detallePedidoDAO.obtenerPorPedido(pedido);
    }

    // Carga las líneas del pedido seleccionado.
    @FXML
    private void cargarLineasSeleccionadas() {

        Pedido pedido = tablaComandas
                .getSelectionModel()
                .getSelectedItem();

        if (pedido == null) {
            mostrarMensaje("Selecciona una comanda.");
            return;
        }

        try {

            seleccionarComanda(pedido);

            tablaLineas.setItems(
                    FXCollections.observableArrayList(
                            lineasComanda
                    )
            );

            lblPedidoSeleccionado.setText(
                    "Pedido número: " + pedido.getId()
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudieron cargar las líneas: "
                            + e.getMessage()
            );
        }
    }

    // Devuelve las líneas de la comanda seleccionada.
    public List<DetallePedido> getLineasComanda() {
        return lineasComanda;
    }

    // Devuelve la comanda seleccionada.
    public Pedido getComandaSeleccionada() {
        return comandaSeleccionada;
    }

    // Marca una comanda como servida.
    public void marcarComoServido(Pedido pedido)
            throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "La comanda no puede ser null"
            );
        }

        pedidoDAO.marcarComoServido(pedido.getId());

        pedido.setEstado("SERVIDO");

        comandasPendientes.removeIf(
                p -> p.getId() == pedido.getId()
        );

        if (comandaSeleccionada != null
                && comandaSeleccionada.getId() == pedido.getId()) {

            comandaSeleccionada = null;
            lineasComanda.clear();
        }
    }

    // Acción del botón "Marcar como servido".
    @FXML
    private void marcarComandaComoServida() {

        if (comandaSeleccionada == null) {
            mostrarMensaje(
                    "Selecciona primero una comanda."
            );
            return;
        }

        try {

            marcarComoServido(comandaSeleccionada);

            tablaComandas.setItems(
                    FXCollections.observableArrayList(
                            comandasPendientes
                    )
            );

            tablaLineas.getItems().clear();

            lblPedidoSeleccionado.setText(
                    "Selecciona un pedido"
            );

            mostrarMensaje(
                    "La comanda se ha marcado como servida."
            );

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo actualizar la comanda: "
                            + e.getMessage()
            );
        }
    }

    // Cierre de sesión.
    @FXML
    private void cerrarSesion() {
        Main.mostrarLogin();
    }

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Restaurante Italiano");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Ha ocurrido un problema");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

