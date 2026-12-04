package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.DetallePedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.Producto;
import java.util.ArrayList;
import java.util.List;

public class DetallePedidoDAO {

    public void guardar(DetallePedido detalle) throws SQLException {

        String sql = "INSERT INTO detalle_pedido "
                + "(idPedido, idProducto, cantidad, precioUnitario) "
                + "VALUES (?, ?, ?, ?)";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, detalle.getPedido().getId());

            ps.setInt(2, detalle.getProducto().getIdProducto());

            ps.setInt(3, detalle.getCantidad());

            ps.setBigDecimal(4, detalle.getPrecioUnitario());

            ps.executeUpdate();
        }
    }

    public List<DetallePedido> obtenerPorPedido(Pedido pedido)
            throws SQLException {

        List<DetallePedido> detalles = new ArrayList<>();

        String sql = "SELECT dp.idPedido, dp.idProducto, "
                + "dp.cantidad, dp.precioUnitario, "
                + "pr.nombre, pr.precio "
                + "FROM detalle_pedido dp "
                + "INNER JOIN producto pr "
                + "ON dp.idProducto = pr.idProducto "
                + "WHERE dp.idPedido = ?";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pedido.getId());

            try (java.sql.ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Producto producto = new Producto();
                    producto.setIdProducto(rs.getInt("idProducto"));
                    producto.setNombre(rs.getString("nombre"));
                    producto.setPrecio(rs.getDouble("precio"));

                    DetallePedido detalle = new DetallePedido();

                    detalle.setPedido(pedido);
                    detalle.setProducto(producto);
                    detalle.setCantidad(rs.getInt("cantidad"));
                    detalle.setPrecioUnitario(
                            rs.getBigDecimal("precioUnitario")
                    );

                    detalles.add(detalle);
                }
            }
        }

        return detalles;
    }

}
