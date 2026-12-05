
package com.restaurante.controller;

import com.restaurante.model.DAO.CategoriaDAO;
import com.restaurante.model.DAO.ProductoDAO;
import com.restaurante.model.entity.Categoria;
import com.restaurante.model.entity.Producto;
import com.restaurante.model.entity.Usuario;
import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.DetallePedido;
import com.restaurante.model.DAO.PedidoDAO;
import com.restaurante.model.DAO.DetallePedidoDAO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CartaClienteController {

    private final CategoriaDAO categoriaDAO;
    private final ProductoDAO productoDAO;
    private final PedidoDAO pedidoDAO;
    private final DetallePedidoDAO detallePedidoDAO;

    private Usuario cliente;

    private List<Categoria> categorias;
    private List<Producto> productos;
    private List<DetallePedido> carrito;

    public CartaClienteController() {
        this.categoriaDAO = new CategoriaDAO();
        this.productoDAO = new ProductoDAO();
        this.pedidoDAO = new PedidoDAO();
        this.detallePedidoDAO = new DetallePedidoDAO();

        this.categorias = new ArrayList<>();
        this.productos = new ArrayList<>();
        this.carrito = new ArrayList<>();
    }

    // Establece el usuario que ha iniciado sesión.
    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    // Carga las categorías y productos de la carta.
    public void cargarCarta() throws Exception {
        categorias = categoriaDAO.getAll();
        productos = productoDAO.getAll();
    }

    public List<Categoria> getCategorias() {
        return categorias;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public List<DetallePedido> getCarrito() {
        return carrito;
    }

    // Añade un producto al carrito.
    public void agregarAlCarrito(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser null"
            );
        }

        // Si el producto ya está en el carrito,
        // incrementamos su cantidad.
        for (DetallePedido detalle : carrito) {

            if (detalle.getProducto().getIdProducto()
                    == producto.getIdProducto()) {

                detalle.setCantidad(detalle.getCantidad() + 1);
                return;
            }
        }

        // Si no existe, creamos un nuevo detalle.
        DetallePedido nuevoDetalle = new DetallePedido(
                producto,
                1,
                BigDecimal.valueOf(producto.getPrecio())
        );

        carrito.add(nuevoDetalle);
    }

    // Elimina un producto del carrito.
    public void eliminarDelCarrito(Producto producto) {

        carrito.removeIf(detalle ->
                detalle.getProducto().getIdProducto()
                        == producto.getIdProducto()
        );
    }

    // Modifica la cantidad de un producto del carrito.
    public void modificarCantidad(Producto producto, int cantidad) {

        if (cantidad <= 0) {
            eliminarDelCarrito(producto);
            return;
        }

        for (DetallePedido detalle : carrito) {

            if (detalle.getProducto().getIdProducto()
                    == producto.getIdProducto()) {

                detalle.setCantidad(cantidad);
                return;
            }
        }
    }

    // Calcula el importe total del carrito.
    public BigDecimal calcularTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido detalle : carrito) {
            total = total.add(detalle.getSubtotal());
        }

        return total;
    }

    // Confirma el pedido y guarda sus detalles.
    public int confirmarPedido() throws Exception {

        if (cliente == null) {
            throw new IllegalStateException(
                    "No hay ningún cliente identificado"
            );
        }

        if (carrito.isEmpty()) {
            throw new IllegalStateException(
                    "El carrito está vacío"
            );
        }

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado("PENDIENTE");

        // Primero guardamos el pedido.
        int idPedido = pedidoDAO.guardar(pedido);

        // Después guardamos cada línea del pedido.
        for (DetallePedido detalle : carrito) {

            detalle.setPedido(pedido);
            detallePedidoDAO.guardar(detalle);
        }

        // Vaciamos el carrito una vez guardado.
        carrito.clear();

        return idPedido;
    }
}

