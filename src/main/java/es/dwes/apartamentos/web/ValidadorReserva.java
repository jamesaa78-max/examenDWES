package es.dwes.apartamentos.web;

import static es.dwes.apartamentos.web.Validacion.esEntero;
import static es.dwes.apartamentos.web.Validacion.esFecha;
import static es.dwes.apartamentos.web.Validacion.esLargo;
import static es.dwes.apartamentos.web.Validacion.esVacio;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Comprueba en el SERVIDOR que lo que llega del formulario de reservas tiene la FORMA correcta
 * (obligatorio, número, fecha). Las reglas (noches, plazas, solapes) son del servicio.
 */
public final class ValidadorReserva {

    private ValidadorReserva() { }

    /** Mapa campo - mensaje con los errores; vacío si todo está bien. */
    public static Map<String, String> validar(String apartamento, String entrada, String salida, String huespedes) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (esVacio(apartamento)) {
            errores.put("apartamento", "Falta el apartamento.");
        } else if (!esLargo(apartamento)) {
            errores.put("apartamento", "El apartamento debe ser un número.");
        }
        if (esVacio(entrada)) {
            errores.put("entrada", "La entrada es obligatoria.");
        } else if (!esFecha(entrada)) {
            errores.put("entrada", "La entrada no es válida (AAAA-MM-DD).");
        }
        if (esVacio(salida)) {
            errores.put("salida", "La salida es obligatoria.");
        } else if (!esFecha(salida)) {
            errores.put("salida", "La salida no es válida (AAAA-MM-DD).");
        }
        if (esVacio(huespedes)) {
            errores.put("huespedes", "El número de huéspedes es obligatorio.");
        } else if (!esEntero(huespedes)) {
            errores.put("huespedes", "Los huéspedes deben ser un número.");
        }
        return errores;
    }
}
