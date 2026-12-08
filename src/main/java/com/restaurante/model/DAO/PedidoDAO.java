package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import com.restaurante.model.entity.Usuario;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public int guardar(Pedido pedido) throws SQLException {

        String sql = "INSERT INTO pedido (idUsuario, fechaHora, estado) "
                + "VALUES (?, ?, ?)";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pedido.getCliente().getIdUsuario());

            ps.setTimestamp(2, Timestamp.valueOf(pedido.getFecha()));

            ps.setString(3, pedido.getEstado());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    int idGenerado = rs.getInt(1);

                    pedido.setId(idGenerado);

                    return idGenerado;
                }
            }
        }

        throw new SQLException("No se pudo recuperar el ID del pedido");
    }


    public List<Pedido> obtenerPendientes() throws SQLException {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = "SELECT p.idPedido, p.idUsuario, p.fechaHora, "
                + "p.estado, u.nombreUsuario "
                + "FROM pedido p "
                + "INNER JOIN usuario u ON p.idUsuario = u.idUsuario "
                + "WHERE p.estado = 'PENDIENTE' "
                + "ORDER BY p.fechaHora ASC";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pedido pedido = new Pedido();

                pedido.setId(rs.getInt("idPedido"));

                // Se crea el Usuario asociado al pedido.
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("idUsuario"));
                usuario.setNombreUsuario(rs.getString("nombreUsuario"));

                pedido.setCliente(usuario);
                pedido.setFecha(rs.getTimestamp("fechaHora").toLocalDateTime());
                pedido.setEstado(rs.getString("estado"));

                pedidos.add(pedido);
            }
        }

        return pedidos;
    }

    public void marcarComoServido(int idPedido) throws SQLException {

        String sql = "UPDATE pedido SET estado = 'SERVIDO' "
                + "WHERE idPedido = ? AND estado = 'PENDIENTE'";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            int filasActualizadas = ps.executeUpdate();

            if (filasActualizadas == 0) {
                throw new SQLException(
                        "No se encontró el pedido pendiente que se quería marcar"
                );
            }
        }
    }

}
