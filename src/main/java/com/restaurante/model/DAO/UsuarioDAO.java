package com.restaurante.model.DAO;

import com.restaurante.model.connection.MySQLConnection;
import com.restaurante.model.entity.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String SQL_GET_BY_NOMBRE = "SELECT * FROM usuario WHERE nombreUsuario = ?";
    private static final String SQL_SAVE_CAMARERO = "INSERT INTO usuario (nombreUsuario, password, rol) " +
                                                        " VALUES (?,?, 'CAMARERO')";
    private static final String SQL_GET_CAMAREROS = "SELECT * FROM usuario WHERE rol = 'CAMARERO' ORDER BY nombreUsuario";
    private static final String SQL_UPDATE_CAMARERO = "UPDATE usuario SET nombreUsuario = ?, password = ?" +
                                                        "WHERE idUsuario = ? AND rol = 'CAMARERO'";
    private static final String SQL_DELETE_CAMARERO = "DELETE FROM usuario WHERE idUsuario = ? AND rol = 'CAMARERO'";

    /**
     * Obtiene un usuario por su nombre de usuario.
     * @param nombreUsuario El nombre de usuario a buscar.
     * @return El objeto Usuario correspondiente o null si no se encuentra.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public Usuario getByNombreUsuario(String nombreUsuario) throws SQLException {
        Usuario resultado = null;
        Connection conn = MySQLConnection.getConnection();

        if (conn == null){
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_NOMBRE)) {
            ps.setString(1, nombreUsuario);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    resultado = new Usuario(
                            rs.getInt("idUsuario"),
                            rs.getString("nombreUsuario"),
                            rs.getString("password"),
                            rs.getString("rol")
                    );
                }
            }
        }
        return resultado;
    }

    /**
     * Guarda un nuevo camarero en la base de datos.
     * @param usuario El objeto Usuario a guardar.
     * @return true si el camarero se guardó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean saveCamarero(Usuario usuario) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if (conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_SAVE_CAMARERO)) {
            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getPassword());
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    /**
     * Obtiene todos los camareros de la base de datos.
     * @return Una lista de objetos Usuario que son camareros.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public  List<Usuario> getCamareros() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();

        if (conn == null){
            return resultado;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_GET_CAMAREROS)) {
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    Usuario usuario = new Usuario(
                            rs.getInt("idUsuario"),
                            rs.getString("nombreUsuario"),
                            rs.getString("password"),
                            rs.getString("rol")
                    );
                    resultado.add(usuario);
                }
            }
        }
        return resultado;
    }

    /**
     * Actualiza un camarero existente en la base de datos.
     * @param usuario El objeto Usuario a actualizar.
     * @return true si el camarero se actualizó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean updateCamarero(Usuario usuario) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if (conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_CAMARERO)) {
            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getPassword());
            ps.setInt(3, usuario.getIdUsuario());
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }

    /**
     * Elimina un camarero de la base de datos.
     * @param idUsuario El ID del camarero a eliminar.
     * @return true si el camarero se eliminó correctamente, false en caso contrario.
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
    public boolean deleteCamarero(int idUsuario) throws SQLException {
        Connection conn = MySQLConnection.getConnection();

        if (conn == null){
            return false;
        }

        try(PreparedStatement ps = conn.prepareStatement(SQL_DELETE_CAMARERO)) {
            ps.setInt(1, idUsuario);
            if(ps.executeUpdate() == 0){
                return false;
            }
        }
        return true;
    }


}
