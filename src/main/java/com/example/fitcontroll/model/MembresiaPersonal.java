package com.example.fitcontroll.model;

import java.io.Serializable;

public class MembresiaPersonal implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 12;

    private final String codigo;
    private Socio socio;

}
