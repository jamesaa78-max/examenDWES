package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Lista, edición y borrado de servicios, de punta a punta. Se repite con los tres modos de datos. */
class ServiciosTodosWebTest extends BaseServletTest {

    private static int filas(String html) {
        return html.split("<tr class=\"servicio\"", -1).length - 1;
    }

    private static String location(java.net.http.HttpResponse<String> r) {
        return r.headers().firstValue("Location").orElse("");
    }

    @Test
    void listaTodosLosServiciosDeTodosLosTrabajadores() throws Exception {
        var respuesta = get("/servicios/todos");
        assertEquals(200, respuesta.statusCode());
        String html = respuesta.body();
        assertEquals(3, filas(html), html);
        assertTrue(html.contains("Marta Alonso Pérez") && html.contains("Luis Blanco Gil"), html);
        assertTrue(html.contains("Entrega de llaves"), html);
    }

    @Test
    void borrarQuitaElServicioYRedirige() throws Exception {
        var respuesta = enviarFormulario("/servicios/todos", "id", "1");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/servicios/todos?ok=borrado"), location(respuesta));
        assertEquals(2, filas(get("/servicios/todos").body()));
    }

    @Test
    void borrarConIdMaloEsUn400YSiNoExisteUn404() throws Exception {
        assertEquals(400, enviarFormulario("/servicios/todos", "id", "x").statusCode());
        assertEquals(404, enviarFormulario("/servicios/todos", "id", "99").statusCode());
    }

    @Test
    void elFormularioDeEdicionVieneRellenoConLosDesplegablesMarcados() throws Exception {
        String html = get("/servicios/editar?id=2").body();
        assertTrue(html.contains("Editar servicio"), html);
        assertTrue(html.contains("value=\"Lavandería\"") && html.contains("value=\"45\""), html);
        assertTrue(html.contains("<option value=\"1\" selected>Marta Alonso Pérez"), html);
        assertTrue(html.contains("<option value=\"2\" selected>Cabaña del Pico"), html);
    }

    @Test
    void editarSinIdOConIdMaloEsUn400YUnoInexistenteUn404() throws Exception {
        assertEquals(400, get("/servicios/editar").statusCode());
        assertEquals(400, get("/servicios/editar?id=x").statusCode());
        assertEquals(404, get("/servicios/editar?id=99").statusCode());
    }

    @Test
    void editarCambiaElServicioSinCrearOtro() throws Exception {
        var respuesta = enviarFormulario("/servicios/editar", "id", "1", "trabajador", "2", "apartamento", "3",
                "nombreServicio", " Cambio de sábanas ", "minutos", "30");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/servicios/todos?ok=guardado"), location(respuesta));
        assertEquals(3, servicios().listar().size());
        var editado = servicios().buscar(1);
        assertEquals("Luis Blanco Gil", editado.trabajador());
        assertEquals("Hórreo de la Villa", editado.apartamento());
        assertEquals("Cambio de sábanas", editado.nombreServicio());
        assertEquals(30, editado.minutos());
    }

    @Test
    void conErroresDeFormaOReglaVuelveAlFormularioConElMensaje() throws Exception {
        var forma = enviarFormulario("/servicios/editar", "id", "1", "trabajador", "x", "apartamento", "1",
                "nombreServicio", "", "minutos", "mucho");
        assertEquals(400, forma.statusCode());
        assertTrue(forma.body().contains("El nombre del servicio es obligatorio."), forma.body());
        assertTrue(forma.body().contains("Los minutos deben ser un número entero."), forma.body());
        var regla = enviarFormulario("/servicios/editar", "id", "1", "trabajador", "1", "apartamento", "1",
                "nombreServicio", "Limpieza", "minutos", "500");
        assertEquals(400, regla.statusCode());
        assertTrue(regla.body().contains("Los minutos deben estar entre 1 y 480."), regla.body());
        assertEquals(90, servicios().buscar(1).minutos(), "Nada ha cambiado");
    }

    @Test
    void editarUnoQueNoExisteEsUn404() throws Exception {
        assertEquals(404, enviarFormulario("/servicios/editar", "id", "99", "trabajador", "1", "apartamento", "1",
                "nombreServicio", "X", "minutos", "10").statusCode());
    }
}
