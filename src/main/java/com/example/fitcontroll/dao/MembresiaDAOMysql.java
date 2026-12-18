package com.example.fitcontroll.dao;

import com.example.fitcontroll.conexion.ConexionBD;
import com.example.fitcontroll.model.EstadoMembresia;
import com.example.fitcontroll.model.Membresia;
import com.example.fitcontroll.model.MembresiaClases;
import com.example.fitcontroll.model.MembresiaMusculacion;
import com.example.fitcontroll.model.MembresiaPersonal;
import com.example.fitcontroll.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAOMysql implements MembresiaDAO {

    private static final int MUSCULACION = 1;
    private static final int CLASES = 2;
    private static final int PERSONAL = 3;

    private static final String SQL_LISTAR = """
            SELECT m.codigo, m.id_tipo, m.duracion_meses, m.estado,
                   m.horario, m.casillero, m.disciplina, m.clases_semana,
                   m.sesiones_mes, m.nivel,
                   s.rut, s.nombre, s.telefono
            FROM membresia m
            JOIN socio s ON s.rut = m.rut_socio
            ORDER BY m.codigo
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO membresia (codigo, id_tipo, rut_socio, duracion_meses, estado,
                                   horario, casillero, disciplina, clases_semana,
                                   sesiones_mes, nivel)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE membresia
            SET rut_socio = ?, duracion_meses = ?, estado = ?,
                horario = ?, casillero = ?, disciplina = ?, clases_semana = ?,
                sesiones_mes = ?, nivel = ?
            WHERE codigo = ?
            """;

    private static final String SQL_ELIMINAR = "DELETE FROM membresia WHERE codigo = ?";

    @Override
    public List<Membresia> obtenerTodas() throws PersistenciaException {
        List<Membresia> membresias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                membresias.add(leerMembresia(filas));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw ErroresBD.traducir("cargar las membresías", e);
        }
        return membresias;
    }

    @Override
    public void insertar(Membresia membresia) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            sentencia.setString(1, membresia.getCodigo());
            sentencia.setInt(2, idTipo(membresia));
            asignarDatos(sentencia, 3, membresia);
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar la membresía.");
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir("registrar la membresía", e);
        }
    }

    @Override
    public void actualizar(Membresia membresia) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarDatos(sentencia, 1, membresia);
            sentencia.setString(10, membresia.getCodigo());
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo actualizar: la membresía ya no existe.");
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir("actualizar la membresía", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo eliminar: la membresía ya no existe.");
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir("eliminar la membresía", e);
        }
    }

    private int idTipo(Membresia membresia) throws SQLException {
        if (membresia instanceof MembresiaMusculacion) {
            return MUSCULACION;
        } else if (membresia instanceof MembresiaClases) {
            return CLASES;
        } else if (membresia instanceof MembresiaPersonal) {
            return PERSONAL;
        }
        throw new SQLException("Tipo de membresía no soportado.");
    }

    private void asignarDatos(PreparedStatement s, int inicio, Membresia m) throws SQLException {
        s.setString(inicio, m.getSocio().getRut());
        s.setInt(inicio + 1, m.getDuracionMeses());
        s.setString(inicio + 2, m.getEstado().name());

        s.setNull(inicio + 3, Types.VARCHAR);
        s.setNull(inicio + 4, Types.BOOLEAN);
        s.setNull(inicio + 5, Types.VARCHAR);
        s.setNull(inicio + 6, Types.INTEGER);
        s.setNull(inicio + 7, Types.INTEGER);
        s.setNull(inicio + 8, Types.VARCHAR);

        if (m instanceof MembresiaMusculacion musculacion) {
            s.setString(inicio + 3, musculacion.getHorario());
            s.setBoolean(inicio + 4, musculacion.isCasillero());
        } else if (m instanceof MembresiaClases clases) {
            s.setString(inicio + 5, clases.getDisciplina());
            s.setInt(inicio + 6, clases.getClasesPorSemana());
        } else if (m instanceof MembresiaPersonal personal) {
            s.setInt(inicio + 7, personal.getSesionesPorMes());
            s.setString(inicio + 8, personal.getNivel());
        } else {
            throw new SQLException("Tipo de membresía no soportado.");
        }
    }

    private Membresia leerMembresia(ResultSet fila) throws SQLException {
        Socio socio = new Socio(fila.getString("rut"), fila.getString("nombre"), fila.getString("telefono"));
        String codigo = fila.getString("codigo");
        int duracion = fila.getInt("duracion_meses");
        EstadoMembresia estado = EstadoMembresia.valueOf(fila.getString("estado"));

        return switch (fila.getInt("id_tipo")) {
            case MUSCULACION -> new MembresiaMusculacion(codigo, socio, duracion, estado,
                    fila.getString("horario"), fila.getBoolean("casillero"));
            case CLASES -> new MembresiaClases(codigo, socio, duracion, estado,
                    fila.getString("disciplina"), fila.getInt("clases_semana"));
            case PERSONAL -> new MembresiaPersonal(codigo, socio, duracion, estado,
                    fila.getInt("sesiones_mes"), fila.getString("nivel"));
            default -> throw new SQLException("Tipo de membresía fuera del catálogo.");
        };
    }
}