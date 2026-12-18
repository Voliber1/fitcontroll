package com.example.fitcontroll.dao;

import com.example.fitcontroll.conexion.ConexionBD;
import com.example.fitcontroll.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOMysql implements SocioDAO {
    private static final String SQL_LISTAR =
            "SELECT rut, nombre, telefono FROM socio ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO socio (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException {
        List<Socio> socios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                socios.add(new Socio(filas.getString("rut"),
                        filas.getString("nombre"), filas.getString("telefono")));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw ErroresBD.traducir("cargar los socios", e);
        }
        return socios;
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            sentencia.setString(1, socio.getRut());
            sentencia.setString(2, socio.getNombre());
            sentencia.setString(3, socio.getTelefono());
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el socio.");
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir("registrar el socio", e);
        }
    }
}
