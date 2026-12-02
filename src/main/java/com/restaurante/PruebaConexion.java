package com.restaurante;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PruebaConexion {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/restaurante";
        String usuario = "root";
        String password = "";

        String sql = """
                SELECT p.nombre AS producto, p.precio, c.nombre AS categoria
                FROM producto p
                JOIN categoria c ON p.idCategoria = c.idCategoria
                ORDER BY p.nombre
                """;

        try (Connection conn = DriverManager.getConnection(url, usuario, password);
             Statement st = conn.createStatement()) {

            System.out.println("Conexión establecida con restaurante");

            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    System.out.println(
                            rs.getString("producto") + " | "
                                    + rs.getBigDecimal("precio") + " € | "
                                    + rs.getString("categoria")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de MySQL: " + e.getMessage());
        }
    }
}
