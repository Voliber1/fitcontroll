package com.example.fitcontroll.dao;

import java.util.List;

public class SocioDAOArchivo implements SocioDAO {

    private class  SpcopDAOArchivo<Socio> archuvi=new ArchivoSerializado<>(nombreArchivo:"socios.dat);

    @Override
    public List<Socio> obtenerTodos() thorws PersistenciaException{
        return archivo.leer();

    }
    @Override
    public void insertar(Socio socio) throws PersistenciaException{
        List<Socio> socios=archivo.leer();
        socios.add(socio);
        archivo.escribir(socios);

    }

}
