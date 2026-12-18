package com.example.fitcontroll.model;

import java.util.List;

public class MembresiaMusculacion extends Membresia implements Congelable{
    private static final long serialVersionUID = 1L;

    public static final String TIPO = "Musculación";
    public static final List<String> HORARIOS = List.of("Mañana", "Tarde", "Libre");

    private static final double COSTO_BASE = 25000;
    private static final double RECARGO_HORARIO_LIBRE = 5000;
    private static final double COSTO_CASILLERO = 3000;

    private String horario;
    private boolean casillero;

    public MembresiaMusculacion(String codigo, Socio socio, int duracionMeses,
                                String horario, boolean casillero) {
        super(codigo, socio, duracionMeses);
        setHorario(horario);
        this.casillero = casillero;
    }

    public MembresiaMusculacion(String codigo, Socio socio, int duracionMeses, EstadoMembresia estado,
                                String horario, boolean casillero) {
        super(codigo, socio, duracionMeses, estado);
        setHorario(horario);
        this.casillero = casillero;
    }

    /** $25.000 al mes; +$5.000 con horario libre; +$3.000 con casillero. */
    @Override
    public double calcularCostoMensual() {
        double costo = COSTO_BASE;
        if ("Libre".equals(horario)) {
            costo += RECARGO_HORARIO_LIBRE;
        }
        if (casillero) {
            costo += COSTO_CASILLERO;
        }
        return costo;
    }

    @Override
    public int diasMaximosCongelamiento() {
        return 30;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = Validador.opcion(horario, HORARIOS, "Horario");
    }

    public boolean isCasillero() {
        return casillero;
    }

    public void setCasillero(boolean casillero) {
        this.casillero = casillero;
    }
}
