package es.dwes.apartamentos.web;

import static es.dwes.apartamentos.web.Validacion.esDecimal;
import static es.dwes.apartamentos.web.Validacion.esVacio;

import java.util.LinkedHashMap;
import java.util.Map;

/** Comprueba la FORMA del formulario de alta de trabajadores. Las reglas (DNI válido y único) son del servicio. */
public final class ValidadorTrabajador {

    private ValidadorTrabajador() { }

    /** Mapa campo - mensaje con los errores; vacío si todo está bien. El IBAN es obligatorio (alta). */
    public static Map<String, String> validar(String nombre, String apellidos, String dni, String direccion,
                                              String iban, String precioHora) {
        return validar(nombre, apellidos, dni, direccion, iban, precioHora, true);
    }

    /** Como {@link #validar(String, String, String, String, String, String)}; al editar, el IBAN puede ir en blanco. */
    public static Map<String, String> validar(String nombre, String apellidos, String dni, String direccion,
                                              String iban, String precioHora, boolean ibanObligatorio) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (esVacio(nombre)) {
            errores.put("nombre", "El nombre es obligatorio.");
        }
        if (esVacio(apellidos)) {
            errores.put("apellidos", "Los apellidos son obligatorios.");
        }
        if (esVacio(dni)) {
            errores.put("dni", "El DNI es obligatorio.");
        }
        if (esVacio(direccion)) {
            errores.put("direccion", "La dirección es obligatoria.");
        }
        if (ibanObligatorio && esVacio(iban)) {
            errores.put("iban", "El IBAN es obligatorio.");
        }
        if (esVacio(precioHora)) {
            errores.put("precioHora", "El precio por hora es obligatorio.");
        } else if (!esDecimal(precioHora)) {
            errores.put("precioHora", "El precio por hora debe ser un número (por ejemplo, 12.50).");
        }
        return errores;
    }
}
