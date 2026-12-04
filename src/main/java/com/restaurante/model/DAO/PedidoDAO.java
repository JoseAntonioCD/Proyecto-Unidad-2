package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PedidoDAO {

    public int guardar(Pedido pedido) throws SQLException {

        String sql = "INSERT INTO pedido (idUsuario, fechaHora, estado) "
                + "VALUES (?, ?, ?)";

        Connection conexion = MySQLConnection.getConnection();

        if (conexion == null) {
            throw new SQLException("No se pudo establecer la conexión con la base de datos");
        }

        try (PreparedStatement ps = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            // PLACEHOLDER:
            ps.setInt(1, pedido.getCliente().getIdUsuario());

            ps.setTimestamp(
                    2,
                    java.sql.Timestamp.valueOf(pedido.getFecha())
            );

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

        throw new SQLException("No se pudo obtener el ID del pedido");
    }
}