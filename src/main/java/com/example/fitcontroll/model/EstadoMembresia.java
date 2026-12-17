package com.example.fitcontroll.model;

import java.io.Serializable;

public class EstadoMembresia implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final EstadoMembresia PENDIENTE_PAGO = new EstadoMembresia("PENDIENTE_PAGO", "Pendiente de pago", 0);
    public static final EstadoMembresia ACTIVA = new EstadoMembresia("ACTIVA", "Activa", 1);
    public static final EstadoMembresia FINALIZADA = new EstadoMembresia("FINALIZADA", "Finalizada", 2);

    private static final EstadoMembresia[] ESTADOS = {PENDIENTE_PAGO, ACTIVA, FINALIZADA};

    private final String nombre;
    private final String etiqueta;
    private final int orden;

    private EstadoMembresia(String nombre, String etiqueta, int orden) {
        this.nombre = nombre;
        this.etiqueta = etiqueta;
        this.orden = orden;
    }

    public static EstadoMembresia[] values() {
        EstadoMembresia[] copia = new EstadoMembresia[ESTADOS.length];
        for (int i = 0; i < ESTADOS.length; i++) {
            copia[i] = ESTADOS[i];
        }
        return copia;
    }

    public static EstadoMembresia valueOf(String nombre) {
        for (EstadoMembresia estado : ESTADOS) {
            if (estado.nombre.equals(nombre)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + nombre);
    }

    public static EstadoMembresia inicial() {
        return ESTADOS[0];
    }

    public boolean esUltimo() {
        return orden == ESTADOS.length - 1;
    }

    public EstadoMembresia siguiente() {
        if (esUltimo()) {
            throw new IllegalStateException("El estado " + etiqueta + " es el ultimo.");
        }
        return ESTADOS[orden + 1];
    }

    public String name() {
        return nombre;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getOrden() {
        return orden;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof EstadoMembresia)) {
            return false;
        }
        EstadoMembresia estado = (EstadoMembresia) otro;
        return nombre.equals(estado.nombre);
    }

    @Override
    public int hashCode() {
        return nombre.hashCode();
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
