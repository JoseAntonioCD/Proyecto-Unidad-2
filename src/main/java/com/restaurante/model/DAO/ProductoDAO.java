package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.Categoria;
import com.restaurante.model.entity.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM producto ORDER BY nombre";
    private static final String SQL_GET_BY_ID = "SELECT * FROM producto WHERE idProducto = ?";
    private static final String SQL_GET_BY_CATEGORIA = "SELECT p.*, c.nombre AS nombreCategoria " +
                                                        "FROM producto p " +
                                                        "INNER JOIN categoria c ON p.idCategoria = c.idCategoria " +
                                                        "WHERE p.idCategoria = ? " +
                                                        "ORDER BY p.nombre";
    private static final String SQL_SAVE = "INSERT INTO producto (nombre, precio, idCategoria) VALUES (?,?,?)";
    private static final String SQL_UPDATE = "UPDATE producto SET nombre = ?, precio = ?, idCategoria = ? " +
                                                "WHERE idProducto = ?";
    private static final String SQL_DELETE = "DELETE FROM producto WHERE idProducto = ?";
    private static final String SQL_GET_TOTAL_PRODUCTOS = "SELECT COUNT(*) AS total FROM producto";
    private static final String SQL_GET_PRODUCTOS_MAS_VENDIDOS = "SELECT p.*, SUM(d.cantidad) AS totalVendido " +
                                                                    "FROM producto p " +
                                                                    "INNER JOIN detalle_pedido d ON p.idProducto = d.idProducto " +
                                                                    "INNER JOIN pedido pe ON d.idPedido = pe.idPedido  " +
                                                                    "WHERE pe.estado = 'SERVIDO' " +
                                                                    "GROUP BY p.idProducto, p.nombre, p.precio, p.idCategoria " +
                                                                    "ORDER BY totalVendido DESC ";
    private static final String SQL_GET_UNIDADES_VENDIDAS = "SELECT SUM(d.cantidad) AS total " +
                                                                "FROM detalle_pedido d " +
                                                                "INNER JOIN pedido pe ON d.idPedido = pe.idPedido " +
                                                                "WHERE d.idProducto = ? AND pe.estado = 'SERVIDO'";

    private static final String SQL_GET_PRODUCTOS_NUNCA_PEDIDOS = "SELECT p.* FROM producto p " +
                                                                    "LEFT JOIN detalle_pedido d ON p.idProducto = d.idProducto " +
                                                                    "WHERE d.idProducto IS NULL";



    public List<Producto> getAll() throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        if(conn == null) {
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL)) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("idProducto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        categoriaDAO.getById(rs.getInt("idCategoria"))
                );
                resultado.add(producto);
            }
        }
        return resultado;
    }

    public Producto getById(int idProducto) throws SQLException {
        Producto resultado = null;
        Connection conn = MySQLConnection.getConnection();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        if(conn == null) {
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                resultado = new Producto(
                        rs.getInt("idProducto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        categoriaDAO.getById(rs.getInt("idCategoria"))
                );
            }
        }
        return resultado;
    }

    public List<Producto> getByCategoria(int idCategoria) throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();

        if(conn == null) {
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_CATEGORIA)) {
            ps.setInt(1, idCategoria);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getInt("idCategoria"),
                        rs.getString("nombreCategoria")
                );
                Producto producto = new Producto(
                        rs.getInt("idProducto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        categoria
                );
                resultado.add(producto);
            }
        }
        return resultado;
    }

    public boolean save(Producto producto) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null) {
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getCategoria().getIdCategoria());

            if(ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    public boolean update(Producto producto) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null) {
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getCategoria().getIdCategoria());
            ps.setInt(4, producto.getIdProducto());

            if(ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    public boolean delete(int idProducto) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if(conn == null) {
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, idProducto);

            if(ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    public int getTotalProductos() throws SQLException {
        int resultado = 0;
        Connection conn = MySQLConnection.getConnection();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_TOTAL_PRODUCTOS)) {
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                resultado = rs.getInt("total");
            }
        }

        return resultado;
    }

    public List<Producto> getProductosMasVendidos() throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_PRODUCTOS_MAS_VENDIDOS)) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("idProducto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        categoriaDAO.getById(rs.getInt("idCategoria"))
                );

                resultado.add(producto);
            }
        }

        return resultado;
    }

    public int getUnidadesVendidas(int idProducto) throws SQLException {
        int resultado = 0;
        Connection conn = MySQLConnection.getConnection();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_UNIDADES_VENDIDAS)) {
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                resultado = rs.getInt("total");
            }
        }

        return resultado;
    }

    public List<Producto> getProductosNuncaPedidos() throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        CategoriaDAO categoriaDAO = new CategoriaDAO();

        if (conn == null) {
            return resultado;
        }

        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_PRODUCTOS_NUNCA_PEDIDOS)) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("idProducto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        categoriaDAO.getById(rs.getInt("idCategoria"))
                );

                resultado.add(producto);
            }
        }

        return resultado;
    }
}

