package com.example.fitcontroll.dao;

public interface SocioDAO {

    List<Socio> obtenerTodos() throws PersistenciaException;

    void insertar(Socio socio) throws PersistenciaException;

}
