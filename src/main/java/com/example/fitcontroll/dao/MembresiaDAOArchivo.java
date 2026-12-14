package com.example.fitcontroll.dao;

import com.example.fitcontroll.model.Membresia;
import java.util.List;

public class MembresiaDAOArchivo implements MembresiaDAO {

    private final ArchivoSerializado<Membresia> archivo = new ArchivoSerializado<>("membresias.dat");

    @Override
    public List<Membresia> obtenerTodas() throws PersistenciaException {
        return archivo.leer();
    }

    @Override
    public void insertar(Membresia membresia) throws PersistenciaException {
        List<Membresia> membresias = archivo.leer();
        membresias.add(membresia);
        archivo.escribir(membresias);
    }

    @Override
    public void actualizar(Membresia membresia) throws PersistenciaException {
        List<Membresia> membresias = archivo.leer();
        for (int i = 0; i < membresias.size(); i++) {
            if (membresias.get(i).getCodigo().equals(membresia.getCodigo())) {
                membresias.set(i, membresia);
                archivo.escribir(membresias);
                return;
            }
        }
        throw new PersistenciaException("No se pudo actualizar: la membresía ya no existe.");
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        List<Membresia> membresias = archivo.leer();
        if (!membresias.removeIf(m -> m.getCodigo().equals(codigo))) {
            throw new PersistenciaException("No se pudo eliminar: la membresía ya no existe.");
        }
        archivo.escribir(membresias);
    }
}
