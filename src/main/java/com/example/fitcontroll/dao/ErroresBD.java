package com.example.fitcontroll.dao;

import java.sql.SQLException;

final class ErroresBD {


    private ErroresBD(){


    }
    static PersistenciaException traducir(String operacion, Exception causa){
        String detalle = "Revisa los datos ingresados.";
        if (causa instanceof SQLException sql) {
            String estado = sql.getSQLState() == null ? "" : sql.getSQLState();
            if (estado.startsWith("08") || estado.startsWith("28")) {
                detalle = "No hay conexión con MySQL: verifica que Laragon esté iniciado.";
            } else if (sql.getErrorCode() == 1049 || sql.getErrorCode() == 1146) {
                detalle = "Falta la base de datos: ejecuta scripts/fitcontrol_mysql.sql.";
            } else if (sql.getErrorCode() == 1062) {
                detalle = "Ya existe un registro con ese identificador.";
            } else if (sql.getErrorCode() == 1451 || sql.getErrorCode() == 1452) {
                detalle = "El registro está relacionado con otro que no existe o que lo usa.";
            }
        } else if (causa instanceof IllegalArgumentException) {
            detalle = "Hay datos en la base que no cumplen las reglas: " + causa.getMessage();
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + detalle, causa);
    }
}

