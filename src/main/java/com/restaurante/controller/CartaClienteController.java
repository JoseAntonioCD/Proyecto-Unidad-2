package com.restaurante.controller;

import com.restaurante.Main;
import com.restaurante.model.DAO.CategoriaDAO;
import com.restaurante.model.DAO.ProductoDAO;
import com.restaurante.model.DAO.PedidoDAO;
import com.restaurante.model.DAO.DetallePedidoDAO;

import com.restaurante.model.entity.Categoria;
import com.restaurante.model.entity.Producto;
import com.restaurante.model.entity.Usuario;
import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.DetallePedido;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CartaClienteController {

    // DAO
    private final CategoriaDAO categoriaDAO;
    private final ProductoDAO productoDAO;
    private final PedidoDAO pedidoDAO;
    private final DetallePedidoDAO detallePedidoDAO;

    // Usuario que ha iniciado sesión
    private Usuario cliente;

    // Datos
    private List<Categoria> categorias;
    private List<Producto> productos;
    private final List<DetallePedido> carrito;

    // Componentes FXML
    @FXML private ComboBox<Categoria> cbCategorias;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colNombreProducto;
    @FXML private TableColumn<Producto, String> colCategoriaProducto;
    @FXML private TableColumn<Producto, Number> colPrecioProducto;

    @FXML private TableView<DetallePedido> tablaCarrito;
    @FXML private TableColumn<DetallePedido, String> colNombreCarrito;
    @FXML private TableColumn<DetallePedido, Number> colCantidadCarrito;
    @FXML private TableColumn<DetallePedido, BigDecimal> colPrecioCarrito;
    @FXML private TableColumn<DetallePedido, BigDecimal> colSubtotalCarrito;

    @FXML private Label lblTotal;

    public CartaClienteController() {
        this.categoriaDAO = new CategoriaDAO();
        this.productoDAO = new ProductoDAO();
        this.pedidoDAO = new PedidoDAO();
        this.detallePedidoDAO = new DetallePedidoDAO();

        this.categorias = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.carrito = new ArrayList<>();
    }

    @FXML
    public void initialize() {

        configurarTablaProductos();
        configurarTablaCarrito();
        configurarComboCategorias();

        cargarCarta();
        actualizarTablaCarrito();
    }

    // Recibe el usuario que ha iniciado sesión.
    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    // Configuración de la tabla de productos.
    private void configurarTablaProductos() {

        colNombreProducto.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colPrecioProducto.setCellValueFactory(
                new PropertyValueFactory<>("precio")
        );

        colCategoriaProducto.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCategoria() != null
                                ? cell.getValue().getCategoria().getNombre()
                                : ""
                )
        );
    }

    // Configuración de la tabla del carrito.
    private void configurarTablaCarrito() {

        colNombreCarrito.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getProducto().getNombre()
                )
        );

        colCantidadCarrito.setCellValueFactory(
                new PropertyValueFactory<>("cantidad")
        );

        colPrecioCarrito.setCellValueFactory(
                new PropertyValueFactory<>("precioUnitario")
        );

        colSubtotalCarrito.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getSubtotal()
                )
        );
    }

    // Configuración del ComboBox de categorías.
    private void configurarComboCategorias() {

        cbCategorias.setConverter(new StringConverter<Categoria>() {

            @Override
            public String toString(Categoria categoria) {
                return categoria == null
                        ? "Todas las categorías"
                        : categoria.getNombre();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });
    }

    // Carga categorías y productos desde la base de datos.
    @FXML
    public void cargarCarta() {

        try {
            categorias = categoriaDAO.getAll();
            productos = productoDAO.getAll();

            cbCategorias.setItems(
                    FXCollections.observableArrayList(categorias)
            );

            cbCategorias.getSelectionModel().clearSelection();

            tablaProductos.setItems(
                    FXCollections.observableArrayList(productos)
            );

        } catch (Exception e) {
            mostrarError(
                    "No se pudo cargar la carta: " + e.getMessage()
            );
        }
    }

    // Filtra los productos por categoría.
    @FXML
    private void filtrarPorCategoria() {

        Categoria categoriaSeleccionada =
                cbCategorias.getValue();

        if (categoriaSeleccionada == null) {
            tablaProductos.setItems(
                    FXCollections.observableArrayList(productos)
            );
            return;
        }

        List<Producto> filtrados = new ArrayList<>();

        for (Producto producto : productos) {

            if (producto.getCategoria() != null
                    && producto.getCategoria().getIdCategoria()
                    == categoriaSeleccionada.getIdCategoria()) {

                filtrados.add(producto);
            }
        }

        tablaProductos.setItems(
                FXCollections.observableArrayList(filtrados)
        );
    }

    // Añade el producto seleccionado al carrito.
    @FXML
    private void agregarProductoSeleccionado() {

        Producto producto = tablaProductos
                .getSelectionModel()
                .getSelectedItem();

        if (producto == null) {
            mostrarMensaje("Selecciona un producto primero.");
            return;
        }

        agregarAlCarrito(producto);
        actualizarTablaCarrito();
    }

    // Lógica para añadir productos al carrito.
    public void agregarAlCarrito(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser null"
            );
        }

        for (DetallePedido detalle : carrito) {

            if (detalle.getProducto().getIdProducto()
                    == producto.getIdProducto()) {

                detalle.setCantidad(
                        detalle.getCantidad() + 1
                );

                return;
            }
        }

        DetallePedido nuevoDetalle = new DetallePedido(
                producto,
                1,
                BigDecimal.valueOf(producto.getPrecio())
        );

        carrito.add(nuevoDetalle);
    }

    // Elimina el producto seleccionado del carrito.
    @FXML
    private void eliminarProductoSeleccionado() {

        DetallePedido detalle = tablaCarrito
                .getSelectionModel()
                .getSelectedItem();

        if (detalle == null) {
            mostrarMensaje("Selecciona un producto del carrito.");
            return;
        }

        carrito.remove(detalle);
        actualizarTablaCarrito();
    }

    // Vacía el carrito.
    @FXML
    private void vaciarCarrito() {

        carrito.clear();
        actualizarTablaCarrito();
    }

    // Muestra el carrito y solicita su foco.
    @FXML
    private void mostrarCarrito() {
        tablaCarrito.requestFocus();
    }

    // Actualiza la tabla y el importe total.
    private void actualizarTablaCarrito() {

        tablaCarrito.setItems(
                FXCollections.observableArrayList(carrito)
        );

        lblTotal.setText(
                calcularTotal().toString() + " €"
        );
    }

    // Calcula el total del carrito.
    public BigDecimal calcularTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido detalle : carrito) {
            total = total.add(detalle.getSubtotal());
        }

        return total;
    }

    // Confirma y guarda el pedido.
    @FXML
    private void confirmarPedido() {

        try {

            if (cliente == null) {
                mostrarError(
                        "No se ha identificado al cliente."
                );
                return;
            }

            if (carrito.isEmpty()) {
                mostrarMensaje("El carrito está vacío.");
                return;
            }

            Pedido pedido = new Pedido();

            pedido.setCliente(cliente);
            pedido.setFecha(LocalDateTime.now());
            pedido.setEstado("PENDIENTE");

            int idPedido = pedidoDAO.guardar(pedido);

            for (DetallePedido detalle : carrito) {

                detalle.setPedido(pedido);

                detallePedidoDAO.guardar(detalle);
            }

            carrito.clear();
            actualizarTablaCarrito();

            mostrarMensaje(
                    "Pedido número " + idPedido
                            + " confirmado correctamente."
            );

        } catch (Exception e) {
            mostrarError(
                    "No se pudo confirmar el pedido: "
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

