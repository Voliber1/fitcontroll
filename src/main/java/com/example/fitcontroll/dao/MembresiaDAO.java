package com.example.fitcontroll.dao;

import com.example.fitcontroll.model.Membresia;

import java.util.List;


public interface MembresiaDAO {
    List<Membresia> obtenerTodas() throws PersistenciaException;

    void insertar(Membresia membresia)throws PersistenciaException;

    void actualizar(Membresia membresia)throws PersistenciaException;

    void eliminar(String codigo)throws PersistenciaException;
}
