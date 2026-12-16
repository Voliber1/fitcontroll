package com.example.fitcontroll.dao;

import com.example.fitcontroll.model.Socio;

import java.util.List;

public class SocioDAOArchivo implements SocioDAO {

    private final  ArchivoSerializado<Socio> archivo =new ArchivoSerializado<>("socios.dat");

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException{
        return archivo.leer();

    }
    @Override
    public void insertar(Socio socio) throws PersistenciaException{
        List<Socio> socios=archivo.leer();
        socios.add(socio);
        archivo.escribir(socios);

    }

}
