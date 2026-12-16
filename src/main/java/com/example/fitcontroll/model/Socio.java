package com.example.fitcontroll.model;

import java.io.Serializable;
import java.util.Objects;

public class Socio implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String rut;
    private String nombre;
    private String telefono;

    public Socio(String rut, String nombre, String telefono) {
        this.rut = Validador.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut(){
        return rut;
    }

    public String getNombre(){
        return nombre;
    }

    public void setNombre(String nombre){
        this.nombre = Validador.texto(nombre, "Nombre del socio", 80);
    }

    public String getTelefono(){
        return telefono;
    }

    public void setTelefono(String telefono){
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public boolean equals(Object otro){
        return otro instanceof Socio socio && rut.equals(socio.rut);
    }

    @Override
    public int hashCode(){
        return Objects.hash(rut);
    }

    @Override
    public String toString(){
        return nombre + " (" + rut + ")";
    }
}
