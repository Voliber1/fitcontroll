package com.example.fitcontroll.model;

public interface Congelable {

    int diasMaximosCongelamiento();

    default String descripcionCongelamiento(){ return "Hasta"+ diasMaximosCongelamiento()+ "dias";}
}
