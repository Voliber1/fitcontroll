package com.example.fitcontroll.model;

import java.io.Serializable;

public abstract class Membresia implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 12;

    private final String codigo;
    private Socio socio;
    private int duracionMeses;
    private EstadoMembresia estado;


    protected Membresia(String codigo, Socio socio, int duracionMeses) {
        this(codigo, socio, duracionMeses, EstadoMembresia.inicial());
    }

    protected Membresia(String codigo, Socio socio, int duracionMeses, EstadoMembresia estado) {
        this.codigo = Validador.codigo(codigo);
        setSocio(socio);
        setDuracionMeses(duracionMeses);
        setEstado(estado);


    }

    public abstract double calcularCostoMensual();

    public abstract String getTipo();

    public double calcularCostoTotal() {
        return calcularCostoMensual() * duracionMeses;
    }

    public double calcularCostoTotal(double descuento) {
        Validador.rango(descuento, 0.0, 1.0, "Descuento");
        return calcularCostoTotal() * (1 - descuento);
    }

    public String getCodigo() {
        return codigo;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("Socio: selecciona o registra un socio.");
        }
        this.socio = socio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = Validador.rango(duracionMeses, DURACION_MINIMA, DURACION_MAXIMA, "Duracion (meses) ")
        ;
    }

    public EstadoMembresia getEstado() {
        return estado;
    }

    public void setEstado(EstadoMembresia estado) {
        this.estado = Validador.opcion(estado, "Estado");
    }

    @Override
    public String toString() {
        return codigo + " . " + getTipo() + " . " + socio.getNombre();
    }

}


