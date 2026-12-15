package com.example.fitcontroll.Conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/fitcontrol";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionDB(){

    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL,USUARIO,CLAVE);
    }
    public static void cerrar(Connection conexion) throws SQLException{
        if(conexion!=null && !conexion.isClosed()){
            conexion.close();
        }
    }
}
