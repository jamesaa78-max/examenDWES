package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** La lista de trabajadores y el borrado, de punta a punta (Tomcat de verdad). Se repite con los tres modos de datos. */
class TrabajadoresWebTest extends BaseServletTest {

    @Test
    void listaLosTrabajadoresSinMostrarElIban() throws Exception {
        String html = get("/trabajadores").body();
        assertEquals(2, html.split("class=\"trabajador\"", -1).length - 1, html);
        assertTrue(html.contains("Alonso Pérez, Marta"), html);
        assertFalse(html.contains("ES0000000000000000000001"), "El IBAN no sale en la vista");
    }

    @Test
    void borrarUnoSinServiciosLoQuitaYRedirige() throws Exception {
        trabajadores().alta("Pelayo", "Zapico", "33333333P", "Plaza 3", "ES3", new BigDecimal("10"));
        var respuesta = enviarFormulario("/trabajadores", "id", "3");
        assertEquals(302, respuesta.statusCode());
        assertTrue(respuesta.headers().firstValue("Location").orElse("").endsWith("/trabajadores?ok=borrado"));
        assertEquals(2, trabajadores().listar().size());
    }

    @Test
    void borrarUnoConServiciosEsUn400ConElMotivo() throws Exception {
        var respuesta = enviarFormulario("/trabajadores", "id", "1");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("No se puede borrar un trabajador con servicios."), respuesta.body());
        assertEquals(2, trabajadores().listar().size());
    }

    @Test
    void borrarConIdMaloEsUn400YSiNoExisteUn404() throws Exception {
        assertEquals(400, enviarFormulario("/trabajadores", "id", "x").statusCode());
        assertEquals(400, enviarFormulario("/trabajadores", "otro", "1").statusCode());
        assertEquals(404, enviarFormulario("/trabajadores", "id", "99").statusCode());
    }
}
