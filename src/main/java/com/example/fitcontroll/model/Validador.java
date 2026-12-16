package com.example.fitcontroll.model;

import java.util.List;

public final class Validador {
    public static String texto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String texto(String valor, String campo, int largoMaximo) {
        String limpio = texto(valor, campo);
        if (limpio.length() > largoMaximo) {
            throw new IllegalArgumentException(campo + " puede tener como maximo " + largoMaximo + " caracteres.");
        }
        return limpio;
    }

    public static int rango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static double rango(double valor, double minimo, double maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static String opcion(String valor, List<String> opciones, String campo) {
        if (valor == null || !opciones.contains(valor)) {
            throw new IllegalArgumentException("Debes seleccionar " + campo + ".");
        }
        return valor;
    }

    public static EstadoMembresia opcion(EstadoMembresia valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("Debes seleccionar " + campo + ".");
        }
        return valor;
    }

    public static int entero(String texto, String campo) {
        String limpio = texto(texto, campo);
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un numero entero.");
        }
    }

    public static String codigo(String valor) {
        String codigo = texto(valor, "Codigo").toUpperCase();
        if (codigo.length() != 7 || !codigo.startsWith("FC-") || !sonDigitos(codigo.substring(3))) {
            throw new IllegalArgumentException("El codigo debe tener el formato FC-0000 (ej: FC-0001).");
        }
        return codigo;
    }

    public static String telefono(String valor) {
        String telefono = texto(valor, "Telefono").replace(" ", "");
        if (telefono.length() != 9 || telefono.charAt(0) != '9' || !sonDigitos(telefono)) {
            throw new IllegalArgumentException("El telefono debe tener 9 digitos y empezar con 9 (ej: 912345678).");
        }
        return telefono;
    }

    public static String rut(String valor) {
        String rut = texto(valor, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        int guion = rut.indexOf('-');
        if (guion == -1 || guion != rut.length() - 2) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9, sin puntos.");
        }
        String numero = rut.substring(0, guion);
        char digito = rut.charAt(rut.length() - 1);
        if (numero.length() < 7 || numero.length() > 8 || !sonDigitos(numero)) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9, sin puntos.");
        }
        if (calcularDigitoVerificador(Integer.parseInt(numero)) != digito) {
            throw new IllegalArgumentException("El digito verificador del RUT no es correcto.");
        }
        return rut;
    }

    public static char calcularDigitoVerificador(int numero) {
        int suma = 0;
        int multiplicador = 2;
        while (numero > 0) {
            suma = suma + (numero % 10) * multiplicador;
            numero = numero / 10;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        } else if (resultado == 10) {
            return 'K';
        } else {
            return (char) ('0' + resultado);
        }
    }

    private static boolean sonDigitos(String texto) {
        if (texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
