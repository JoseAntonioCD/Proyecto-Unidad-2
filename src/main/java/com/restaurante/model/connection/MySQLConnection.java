package com.restaurante.model.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnection {
    private static Connection conn = null;

    private static final String URL = "jdbc:mysql://localhost:3306/restaurante";
    private static final String USER = "root";
    private static final String PASSWORD = "";


    private MySQLConnection(){}

    /**
     * Método static que devuelve la conexión a la bd
     * @return la conexión o null en caso de error
     */
    public static Connection getConnection(){
        if (conn == null){
            try{
                conn = DriverManager.getConnection(URL,USER,PASSWORD);
            }catch(SQLException ex){
                ex.printStackTrace();
                conn = null;
            }
        }
        return conn;
    }
    public static void close() {
        if(conn != null) {
            try {
                conn.close();
            }catch(SQLException ex) {

            }
        }
    }

}
