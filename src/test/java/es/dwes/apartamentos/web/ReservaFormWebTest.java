package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** El formulario de reservas (crear y editar), de punta a punta. Se repite con los tres modos de datos. */
class ReservaFormWebTest extends BaseServletTest {

    private static String location(java.net.http.HttpResponse<String> r) {
        return r.headers().firstValue("Location").orElse("");
    }

    @Test
    void elFormularioNuevoOfreceTodosLosApartamentosYPreseleccionaElPedido() throws Exception {
        String html = get("/reservas/form?apartamento=2").body();
        assertTrue(html.contains("Nueva reserva"), html);
        assertEquals(3, html.split("<option value=", -1).length - 1, html);
        assertTrue(html.contains("<option value=\"2\" selected>"), html);
    }

    @Test
    void elFormularioDeEdicionVieneRellenoYFijaElApartamento() throws Exception {
        String html = get("/reservas/form?id=1").body();
        assertTrue(html.contains("Editar reserva"), html);
        assertTrue(html.contains("value=\"" + reservas().buscar(1).entrada() + "\""), html);
        assertTrue(html.contains("value=\"3\""), html);
        assertTrue(html.contains("name=\"apartamento\" value=\"1\""), html);
        assertFalse(html.contains("<option value="), "Al editar no se elige apartamento");
    }

    @Test
    void unIdMaloEsUn400YUnoInexistenteUn404() throws Exception {
        assertEquals(400, get("/reservas/form?id=x").statusCode());
        assertEquals(400, get("/reservas/form?apartamento=x").statusCode());
        assertEquals(404, get("/reservas/form?id=99").statusCode());
    }

    @Test
    void crearGuardaYRedirigeALasReservasDelApartamento() throws Exception {
        var respuesta = enviarFormulario("/reservas/form", "apartamento", "2", "entrada", "2027-01-10", "salida", "2027-01-12",
                "huespedes", " 4 ");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/reservas?apartamento=2&ok=guardado"), location(respuesta));
        assertEquals(2, reservas().delApartamento(2).size());
    }

    @Test
    void editarCambiaFechasYHuespedesSinCrearOtra() throws Exception {
        var respuesta = enviarFormulario("/reservas/form", "id", "2", "apartamento", "2", "entrada", "2027-02-01",
                "salida", "2027-02-04", "huespedes", "6");
        assertEquals(302, respuesta.statusCode());
        assertEquals(2, reservas().todas().size());
        var editada = reservas().buscar(2);
        assertEquals("2027-02-01", editada.entrada().toString());
        assertEquals(3, editada.noches());
        assertEquals(6, editada.huespedes());
    }

    @Test
    void conErroresDeFormaMuestraTodosLosMensajesYConservaLoEscrito() throws Exception {
        var respuesta = enviarFormulario("/reservas/form", "apartamento", "2", "entrada", "mañana", "salida", "",
                "huespedes", "<b>muchos</b>");
        assertEquals(400, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("La entrada no es válida"), html);
        assertTrue(html.contains("La salida es obligatoria."), html);
        assertTrue(html.contains("Los huéspedes deben ser un número."), html);
        assertTrue(html.contains("value=\"mañana\""), html);
        assertTrue(html.contains("&lt;b&gt;muchos&lt;/b&gt;"), "El valor escrito se escapa: " + html);
        assertFalse(html.contains("<b>muchos</b>"), html);
        assertEquals(2, reservas().todas().size());
    }

    @Test
    void unaReglaRotaMuestraSuMensaje() throws Exception {
        var plazas = enviarFormulario("/reservas/form", "apartamento", "3", "entrada", "2027-01-10", "salida", "2027-01-12",
                "huespedes", "5");
        assertEquals(400, plazas.statusCode());
        assertTrue(plazas.body().contains("El apartamento solo tiene 2 plazas."), plazas.body());
        enviarFormulario("/reservas/form", "apartamento", "3", "entrada", "2027-01-10", "salida", "2027-01-12", "huespedes", "2");
        var solape = enviarFormulario("/reservas/form", "apartamento", "3", "entrada", "2027-01-11", "salida", "2027-01-13",
                "huespedes", "2");
        assertEquals(400, solape.statusCode());
        assertTrue(solape.body().contains("El apartamento ya está reservado en esas fechas."), solape.body());
    }

    @Test
    void alEditarUnaReglaRotaVuelveAlFormularioDeEdicion() throws Exception {
        var respuesta = enviarFormulario("/reservas/form", "id", "1", "apartamento", "1", "entrada", "2027-01-10",
                "salida", "2027-01-12", "huespedes", "9");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("El apartamento solo tiene 4 plazas."), respuesta.body());
        assertTrue(respuesta.body().contains("Editar reserva"), respuesta.body());
    }

    @Test
    void unApartamentoInexistenteEsUnaReglaRotaUnaReservaInexistenteUn404YSinApartamentoUn400() throws Exception {
        var sinApartamento = enviarFormulario("/reservas/form", "apartamento", "99", "entrada", "2027-01-10",
                "salida", "2027-01-12", "huespedes", "2");
        assertEquals(400, sinApartamento.statusCode());
        assertTrue(sinApartamento.body().contains("El apartamento no existe."), sinApartamento.body());
        assertEquals(404, enviarFormulario("/reservas/form", "id", "99", "apartamento", "1", "entrada", "2027-01-10",
                "salida", "2027-01-12", "huespedes", "2").statusCode());
        assertEquals(400, enviarFormulario("/reservas/form", "entrada", "2027-01-10", "salida", "2027-01-12",
                "huespedes", "2").statusCode());
    }
}
