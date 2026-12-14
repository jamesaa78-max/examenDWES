package es.dwes.apartamentos.web;

import static es.dwes.apartamentos.web.Validacion.esEntero;
import static es.dwes.apartamentos.web.Validacion.esLargo;
import static es.dwes.apartamentos.web.Validacion.esVacio;

import java.util.LinkedHashMap;
import java.util.Map;

/** Comprueba la FORMA del formulario de servicios. Las reglas (minutos 1-480, existencia) son del servicio. */
public final class ValidadorServicio {

    private ValidadorServicio() { }

    /** Mapa campo - mensaje con los errores; vacío si todo está bien. */
    public static Map<String, String> validar(String trabajador, String apartamento, String nombreServicio,
                                              String minutos) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (esVacio(trabajador)) {
            errores.put("trabajador", "Falta el trabajador.");
        } else if (!esLargo(trabajador)) {
            errores.put("trabajador", "El trabajador debe ser un número.");
        }
        if (esVacio(apartamento)) {
            errores.put("apartamento", "Elige un apartamento.");
        } else if (!esLargo(apartamento)) {
            errores.put("apartamento", "El apartamento debe ser un número.");
        }
        if (esVacio(nombreServicio)) {
            errores.put("nombreServicio", "El nombre del servicio es obligatorio.");
        } else if (nombreServicio.trim().length() > 80) {
            errores.put("nombreServicio", "El nombre del servicio no puede pasar de 80 caracteres.");
        }
        if (esVacio(minutos)) {
            errores.put("minutos", "Los minutos son obligatorios.");
        } else if (!esEntero(minutos)) {
            errores.put("minutos", "Los minutos deben ser un número entero.");
        }
        return errores;
    }
}
