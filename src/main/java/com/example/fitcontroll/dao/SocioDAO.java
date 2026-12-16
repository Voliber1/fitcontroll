package com.example.fitcontroll.dao;

import com.example.fitcontroll.model.Socio;

import java.util.List;

public interface SocioDAO {

    List<Socio> obtenerTodos() throws PersistenciaException;

    void insertar(Socio socio) throws PersistenciaException;

}
