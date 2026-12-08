package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM categoria ORDER BY nombre";
    private static final String SQL_GET_BY_ID = "SELECT * FROM categoria WHERE idCategoria = ?";
    private static final String SQL_SAVE = "INSERT INTO categoria (nombre) VALUES (?)";
    private static final String SQL_UPDATE = "UPDATE categoria SET nombre = ? WHERE idCategoria = ?";
    private static final String SQL_DELETE = "DELETE FROM categoria WHERE idCategoria = ?";
    private static final String SQL_GET_TOTAL_PRODUCTOS_POR_CATEGORIA = "SELECT COUNT(p.idProducto) AS total " +
                                                                        "FROM categoria c " +
                                                                        "LEFT JOIN producto p ON c.idCategoria = p.idCategoria " +
                                                                        "WHERE c.idCategoria = ?";
    private static final String SQL_GET_INGRESOS_POR_CATEGORIA = "SELECT SUM(d.cantidad * d.precioUnitario) AS total " +
                                                                    "FROM categoria c " +
                                                                    "INNER JOIN producto p ON c.idCategoria = p.idCategoria " +
                                                                    "INNER JOIN detalle_pedido d ON p.idProducto = d.idProducto " +
                                                                    "INNER JOIN pedido pe ON d.idPedido = pe.idPedido " +
                                                                    "WHERE c.idCategoria = ? AND pe.estado = 'SERVIDO'";
    /**
     * Obtiene todas las categorías de la base de datos.
     * @return Una lista de objetos Categoria.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public List<Categoria> getAll() throws SQLException {
        List<Categoria> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();

        if(conn == null){
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getInt("idCategoria"),
                        rs.getString("nombre")
                );
                resultado.add(categoria);
            }
        }
        return resultado;
    }

    /**
     * Obtiene una categoría por su ID.
     * @param idCategoria El ID de la categoría a obtener.
     * @return El objeto Categoria correspondiente o null si no se encuentra.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public Categoria getById(int idCategoria ) throws SQLException {
        Categoria resultado = null;
        Connection conn = MySQLConnection.getConnection();

        if(conn == null){
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                resultado = new Categoria(
                        rs.getInt("idCategoria"),
                        rs.getString("nombre")
                );
            }
        }
        return resultado;
    }

    /**
     * Guarda una nueva categoría en la base de datos.
     * @param categoria El objeto Categoria a guardar.
     * @return true si la categoría se guardó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean save(Categoria categoria) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, categoria.getNombre());
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    /**
     * Actualiza una categoría existente en la base de datos.
     * @param categoria El objeto Categoria a actualizar.
     * @return true si la categoría se actualizó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean update(Categoria categoria) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, categoria.getNombre());
            ps.setInt(2, categoria.getIdCategoria());
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    /**
     * Elimina una categoría de la base de datos.
     * @param categoria El objeto Categoria a eliminar.
     * @return true si la categoría se eliminó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean delete(Categoria categoria) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, categoria.getIdCategoria());
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    /**
     * Obtiene el total de productos por categoría.
     * @param idCategoria El ID de la categoría.
     * @return El total de productos.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public int getTotalProductosPorCategoria(int idCategoria) throws SQLException {
        int resultado = 0;
        Connection conn = MySQLConnection.getConnection();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_TOTAL_PRODUCTOS_POR_CATEGORIA)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                resultado = rs.getInt("total");
            }
        }

        return resultado;
    }

    /**
     * Obtiene los ingresos totales por categoría.
     * @param idCategoria El ID de la categoría.
     * @return Los ingresos totales.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public double getIngresosPorCategoria(int idCategoria) throws SQLException {
        double resultado = 0;
        Connection conn = MySQLConnection.getConnection();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_INGRESOS_POR_CATEGORIA)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                resultado = rs.getDouble("total");
            }
        }

        return resultado;
    }
}
