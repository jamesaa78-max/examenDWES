package es.dwes.apartamentos.web;

import static es.dwes.apartamentos.web.Validacion.esDecimal;
import static es.dwes.apartamentos.web.Validacion.esEntero;
import static es.dwes.apartamentos.web.Validacion.esVacio;

import java.util.LinkedHashMap;
import java.util.Map;

/** Comprueba la FORMA del formulario de apartamentos. Las reglas (plazas 1-20, nombre único) son del servicio. */
public final class ValidadorApartamento {

    private ValidadorApartamento() { }

    /** Mapa campo - mensaje con los errores; vacío si todo está bien. */
    public static Map<String, String> validar(String nombre, String ciudad, String plazas, String precioNoche) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (esVacio(nombre)) {
            errores.put("nombre", "El nombre es obligatorio.");
        } else if (nombre.trim().length() > 80) {
            errores.put("nombre", "El nombre no puede pasar de 80 caracteres.");
        }
        if (esVacio(ciudad)) {
            errores.put("ciudad", "La ciudad es obligatoria.");
        }
        if (esVacio(plazas)) {
            errores.put("plazas", "Las plazas son obligatorias.");
        } else if (!esEntero(plazas)) {
            errores.put("plazas", "Las plazas deben ser un número entero.");
        }
        if (esVacio(precioNoche)) {
            errores.put("precioNoche", "El precio por noche es obligatorio.");
        } else if (!esDecimal(precioNoche)) {
            errores.put("precioNoche", "El precio por noche debe ser un número (por ejemplo, 90.50).");
        }
        return errores;
    }
}
