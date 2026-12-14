package es.dwes.apartamentos.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Comprobaciones de FORMA de lo que llega de un formulario (todo llega como texto). Las usan los validadores. */
final class Validacion {

    private Validacion() { }

    static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    static boolean esEntero(String texto) {
        try {
            Integer.parseInt(texto.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean esLargo(String texto) {
        try {
            Long.parseLong(texto.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean esDecimal(String texto) {
        try {
            new BigDecimal(texto.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean esFecha(String texto) {
        try {
            LocalDate.parse(texto.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
