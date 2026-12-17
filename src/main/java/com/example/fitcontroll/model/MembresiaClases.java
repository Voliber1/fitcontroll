package com.example.fitcontroll.model;

import java.util.List;

public class MembresiaClases extends Membresia implements Congelable{

    private static final long serialVersionUID = 1L;

    public static final String TIPO = "Clases grupales";
    public static final List<String> DISCIPLINAS = List.of("Yoga", "Spinning", "Funcional", "Zumba");
    public static final int CLASES_MINIMAS = 1;
    public static final int CLASES_MAXIMAS = 5;

    private static final double COSTO_BASE = 15000;
    private static final double COSTO_POR_CLASE_SEMANAL = 4000;

    private String disciplina;
    private int clasesPorSemana;

    public MembresiaClases(String codigo, Socio socio, int duracionMeses,
                           String disciplina, int clasesPorSemana) {
        super(codigo, socio, duracionMeses);
        setDisciplina(disciplina);
        setClasesPorSemana(clasesPorSemana);
    }

    public MembresiaClases(String codigo, Socio socio, int duracionMeses, EstadoMembresia estado,
                           String disciplina, int clasesPorSemana) {
        super(codigo, socio, duracionMeses, estado);
        setDisciplina(disciplina);
        setClasesPorSemana(clasesPorSemana);
    }

    @Override
    public double calcularCostoMensual() {
        return COSTO_BASE + COSTO_POR_CLASE_SEMANAL * clasesPorSemana;
    }

    @Override
    public int diasMaximosCongelamiento() {
        return 15;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = Validador.opcion(disciplina, DISCIPLINAS, "Disciplina");
    }

    public int getClasesPorSemana() {
        return clasesPorSemana;
    }

    public void setClasesPorSemana(int clasesPorSemana) {
        this.clasesPorSemana = Validador.rango(clasesPorSemana, CLASES_MINIMAS, CLASES_MAXIMAS, "Clases por semana");
    }
}
