package com.example.fitcontroll.repository;

import com.example.fitcontroll.model.MembresiaClases;
import com.example.fitcontroll.model.MembresiaMusculacion;
import com.example.fitcontroll.model.MembresiaPersonal;

import java.util.Map;

public final class Variantes {

    public static final boolean R1_AVANCE_ESTADO = true;

    public static final boolean R2_LIMITE_POR_SOCIO = false;
    public static final int LIMITE_POR_SOCIO = 3;

    public static final boolean R3_CAPACIDAD_POR_TIPO = false;
    public static final Map<String, Integer> CAPACIDAD_POR_TIPO = Map.of(
            MembresiaMusculacion.TIPO, 20,
            MembresiaClases.TIPO, 15,
            MembresiaPersonal.TIPO, 5);

    public static final boolean R4_DESCUENTO_CANTIDAD = false;
    public static final int MINIMO_PARA_DESCUENTO = 3;
    public static final double DESCUENTO = 0.10;

    private Variantes() {
    }
}