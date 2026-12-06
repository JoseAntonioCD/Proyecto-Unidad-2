package com.restaurante.model.connection;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class MySQLConnection {

    private static final MySQLConnection instancia = new MySQLConnection();

    private Connection conn = null;


    private MySQLConnection() {
    }


    public static MySQLConnection getInstance() {
        return instancia;
    }


    private static Properties cargarConfiguracion() throws IOException {

        Properties propiedades = new Properties();

        try (FileInputStream archivo = new FileInputStream("db.properties")) {
            propiedades.load(archivo);
        }

        return propiedades;
    }


    public static Connection getConnection() {

        MySQLConnection mysql = getInstance();

        try {
            if (mysql.conn == null || mysql.conn.isClosed()) {

                Properties propiedades = cargarConfiguracion();

                String url = propiedades.getProperty("db.url");
                String usuario = propiedades.getProperty("db.user");
                String password = propiedades.getProperty("db.password");

                mysql.conn = DriverManager.getConnection(url, usuario, password);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            mysql.conn = null;

        } catch (IOException ex) {
            System.out.println("Error al leer el archivo de configuración");
            ex.printStackTrace();
            mysql.conn = null;
        }

        return mysql.conn;
    }


    public static void close() {

        MySQLConnection mysql = getInstance();

        if (mysql.conn != null) {
            try {
                mysql.conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            } finally {
                mysql.conn = null;
            }
        }
    }
}
