package com.example.fitcontroll.model;

import java.io.Serializable;
import java.util.List;

public class MembresiaPersonal extends Membresia {

    private static final long serialVersionUID = 1L;

    public static final String TIPO = "Entrenamiento personal";
    public static final List<String> NIVELES = List.of("Principiante", "Intermedio", "Avanzado");
    public static final int SESIONES_MINIMAS = 4;
    public static final int SESIONES_MAXIMAS = 20;

    private static final double COSTO_POR_SESION = 12000;
    private static final double RECARGO_AVANZADO = 0.20;

    private int sesionesPorMes;
    private String nivel;

    public MembresiaPersonal(String codigo, Socio socio, int duracionMeses,
                             int sesionesPorMes, String nivel) {
        super(codigo, socio, duracionMeses);
        setSesionesPorMes(sesionesPorMes);
        setNivel(nivel);
    }

    public MembresiaPersonal(String codigo, Socio socio, int duracionMeses, EstadoMembresia estado,
                             int sesionesPorMes, String nivel) {
        super(codigo, socio, duracionMeses, estado);
        setSesionesPorMes(sesionesPorMes);
        setNivel(nivel);
    }

    @Override
    public double calcularCostoMensual() {
        double costo = COSTO_POR_SESION * sesionesPorMes;
        if ("Avanzado".equals(nivel)) {
            costo += costo * RECARGO_AVANZADO;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getSesionesPorMes() {
        return sesionesPorMes;
    }

    public void setSesionesPorMes(int sesionesPorMes) {
        this.sesionesPorMes = Validador.rango(sesionesPorMes, SESIONES_MINIMAS, SESIONES_MAXIMAS, "Sesiones al mes");
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = Validador.opcion(nivel, NIVELES, "Nivel");
    }
}
