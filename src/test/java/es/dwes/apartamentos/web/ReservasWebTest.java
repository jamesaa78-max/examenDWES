package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** La lista de reservas, de punta a punta (Tomcat de verdad). Se repite con los tres modos de datos. */
class ReservasWebTest extends BaseServletTest {

    private static int filas(String html) {
        return html.split("<tr class=\"reserva", -1).length - 1;
    }

    @Test
    void sinFiltroListaTodasLasReservas() throws Exception {
        var respuesta = get("/reservas");
        assertEquals(200, respuesta.statusCode());
        String html = respuesta.body();
        assertEquals(2, filas(html), html);
        assertTrue(html.contains("Casa del Río") && html.contains("Cabaña del Pico"), html);
        assertTrue(html.contains("270.00 €"), "Importe de 3 noches a 90 €: " + html);
    }

    @Test
    void conFiltroListaSoloLasDelApartamento() throws Exception {
        String html = get("/reservas?apartamento=1").body();
        assertTrue(html.contains("Reservas de Casa del Río"), html);
        assertEquals(1, filas(html), html);
        assertTrue(html.contains("<option value=\"1\" selected>"), "El filtro queda marcado: " + html);
    }

    @Test
    void sinReservasLoDice() throws Exception {
        assertTrue(get("/reservas?apartamento=3").body().contains("No hay reservas."));
    }

    @Test
    void unIdNoNumericoEsUn400YUnoQueNoExisteUn404() throws Exception {
        assertEquals(400, get("/reservas?apartamento=x").statusCode());
        assertEquals(404, get("/reservas?apartamento=99").statusCode());
    }

    @Test
    void noSeBorraUnaReservaConfirmada() throws Exception {
        var respuesta = enviarFormulario("/reservas", "id", "1");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Cancela la reserva antes de borrarla."), respuesta.body());
        assertEquals(2, filas(respuesta.body()), "La lista sigue en pantalla");
        assertEquals(2, reservas().todas().size());
    }

    @Test
    void borrarConIdMaloEsUn400YSiNoExisteUn404() throws Exception {
        assertEquals(400, enviarFormulario("/reservas", "id", "x").statusCode());
        assertEquals(400, enviarFormulario("/reservas", "otro", "1").statusCode());
        assertEquals(404, enviarFormulario("/reservas", "id", "99").statusCode());
    }
}
