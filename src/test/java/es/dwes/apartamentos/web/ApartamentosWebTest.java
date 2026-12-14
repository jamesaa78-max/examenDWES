package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** La web de apartamentos (lista, cerrar y borrar), de punta a punta (Tomcat de verdad). Se repite con los tres modos. */
class ApartamentosWebTest extends BaseServletTest {

    private static int filas(String html) {
        return html.split("class=\"apartamento\"", -1).length - 1;
    }

    private static String location(java.net.http.HttpResponse<String> respuesta) {
        return respuesta.headers().firstValue("Location").orElse("");
    }

    @Test
    void listaTodosLosApartamentos() throws Exception {
        var respuesta = get("/apartamentos");
        assertEquals(200, respuesta.statusCode());
        assertTrue(tipo(respuesta).startsWith("text/html"), tipo(respuesta));
        assertEquals(3, filas(respuesta.body()), respuesta.body());
        assertTrue(respuesta.body().contains("Casa del Río"));
    }

    @Test
    void filtraPorCiudadYConservaElFiltro() throws Exception {
        String html = get("/apartamentos?ciudad=" + java.net.URLEncoder.encode(" Llanes ", "UTF-8")).body();
        assertEquals(2, filas(html), html);
        assertTrue(html.contains("value=\"Llanes\""), html);
        assertEquals(0, filas(get("/apartamentos?ciudad=Avil%C3%A9s").body()));
    }

    @Test
    void cerrarCancelaLasReservasYRedirige() throws Exception {
        var respuesta = enviarFormulario("/apartamentos/cerrar", "apartamento", "1");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/apartamentos?ok=cerrado"), location(respuesta));
        assertEquals("CANCELADA", reservas().delApartamento(1).get(0).estado());
    }

    @Test
    void cerrarConUnIdQueNoEsNumeroEsUn400YSiNoExisteUn404() throws Exception {
        assertEquals(400, enviarFormulario("/apartamentos/cerrar", "apartamento", "x").statusCode());
        assertEquals(400, enviarFormulario("/apartamentos/cerrar", "otro", "1").statusCode());
        assertEquals(404, enviarFormulario("/apartamentos/cerrar", "apartamento", "99").statusCode());
    }

    @Test
    void cerrarPorGetNoEstaPermitido() throws Exception {
        assertEquals(405, get("/apartamentos/cerrar").statusCode());
    }

    @Test
    void borrarUnoSinReservasNiServiciosLoQuitaYRedirige() throws Exception {
        var respuesta = enviarFormulario("/apartamentos", "id", "3");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/apartamentos?ok=borrado"), location(respuesta));
        assertEquals(2, filas(get("/apartamentos").body()));
        assertTrue(get("/apartamentos?ok=borrado").body().contains("Borrado correctamente."));
    }

    @Test
    void borrarUnoConReservasOServiciosEsUn400ConElMotivo() throws Exception {
        var respuesta = enviarFormulario("/apartamentos", "id", "1");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("No se puede borrar un apartamento con reservas o servicios."), respuesta.body());
        assertEquals(3, filas(respuesta.body()), "La lista sigue en pantalla");
        assertEquals(3, apartamentos().listar(null).size());
    }

    @Test
    void borrarConUnIdMaloEsUn400YSiNoExisteUn404() throws Exception {
        assertEquals(400, enviarFormulario("/apartamentos", "id", "x").statusCode());
        assertEquals(400, enviarFormulario("/apartamentos", "otro", "1").statusCode());
        assertEquals(404, enviarFormulario("/apartamentos", "id", "99").statusCode());
    }
}
