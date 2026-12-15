package com.example.fitcontroll.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ArchivoSerializado<T> {


    private final File archivo;

    ArchivoSerializado(String nombreArchivo) {
        this.archivo = new File(nombreArchivo);
    }

    List<T> leer() throws PersistenciaException {
        if (!archivo.exists()) {
            return new ArrayList<>();

        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            return new ArrayList<>((List<T>) entrada.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo.getName() + ".", e);
        }
    }

    void escribir(List<T> datos) throws PersistenciaException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(new ArrayList<>(datos));
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el archivo " + archivo.getName() + ".", e);
        }
    }
}
