package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** El formulario de apartamentos (crear y editar), de punta a punta. Se repite con los tres modos de datos. */
class ApartamentoFormWebTest extends BaseServletTest {

    private static String location(java.net.http.HttpResponse<String> r) {
        return r.headers().firstValue("Location").orElse("");
    }

    @Test
    void elFormularioNuevoVieneVacio() throws Exception {
        var respuesta = get("/apartamentos/form");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Nuevo apartamento"), respuesta.body());
        assertFalse(respuesta.body().contains("Casa del Río"));
    }

    @Test
    void elFormularioDeEdicionVieneRellenoConLosDatosDelApartamento() throws Exception {
        String html = get("/apartamentos/form?id=1").body();
        assertTrue(html.contains("Editar apartamento"), html);
        assertTrue(html.contains("value=\"Casa del Río\""), html);
        assertTrue(html.contains("value=\"Cangas de Onís\""), html);
        assertTrue(html.contains("value=\"4\""), html);
        assertTrue(html.contains("value=\"90.00\""), html);
        assertTrue(html.contains("name=\"petFriendly\" checked"), "Es pet-friendly: " + html);
        assertFalse(get("/apartamentos/form?id=2").body().contains("name=\"petFriendly\" checked"));
    }

    @Test
    void unIdMaloEsUn400YUnoInexistenteUn404() throws Exception {
        assertEquals(400, get("/apartamentos/form?id=x").statusCode());
        assertEquals(404, get("/apartamentos/form?id=99").statusCode());
    }

    @Test
    void crearGuardaYRedirigeALaLista() throws Exception {
        var respuesta = enviarFormulario("/apartamentos/form", "nombre", " Alameda ", "ciudad", "Llanes",
                "plazas", "3", "precioNoche", "65.50", "petFriendly", "on");
        assertEquals(302, respuesta.statusCode());
        assertTrue(location(respuesta).endsWith("/apartamentos?ok=guardado"), location(respuesta));
        var creado = apartamentos().listar("Llanes").stream().filter(a -> a.nombre().equals("Alameda")).findFirst().orElseThrow();
        assertTrue(creado.petFriendly());
        assertEquals(3, creado.plazas());
        assertTrue(get("/apartamentos?ok=guardado").body().contains("Cambios guardados."));
    }

    @Test
    void sinLaCasillaElApartamentoNoAdmiteMascotas() throws Exception {
        enviarFormulario("/apartamentos/form", "nombre", "Alameda", "ciudad", "Llanes", "plazas", "3", "precioNoche", "65");
        assertFalse(apartamentos().listar("Llanes").stream().filter(a -> a.nombre().equals("Alameda")).findFirst().orElseThrow().petFriendly());
    }

    @Test
    void editarCambiaLosDatosSinCrearOtro() throws Exception {
        var respuesta = enviarFormulario("/apartamentos/form", "id", "2", "nombre", "Cabaña del Pico", "ciudad", "Ribadesella",
                "plazas", "5", "precioNoche", "110", "petFriendly", "on");
        assertEquals(302, respuesta.statusCode());
        assertEquals(3, apartamentos().listar(null).size());
        var editado = apartamentos().buscar(2);
        assertEquals("Ribadesella", editado.ciudad());
        assertEquals(5, editado.plazas());
        assertTrue(editado.petFriendly());
    }

    @Test
    void conErroresDeFormaMuestraTodosLosMensajesYConservaLoEscrito() throws Exception {
        var respuesta = enviarFormulario("/apartamentos/form", "nombre", "", "ciudad", "<b>X</b>", "plazas", "muchas",
                "precioNoche", "caro");
        assertEquals(400, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("El nombre es obligatorio."), html);
        assertTrue(html.contains("Las plazas deben ser un número entero."), html);
        assertTrue(html.contains("El precio por noche debe ser un número"), html);
        assertTrue(html.contains("&lt;b&gt;X&lt;/b&gt;"), html);
        assertFalse(html.contains("<b>X</b>"), html);
        assertEquals(3, apartamentos().listar(null).size());
    }

    @Test
    void unaReglaRotaMuestraSuMensaje() throws Exception {
        var repetido = enviarFormulario("/apartamentos/form", "nombre", "Casa del Río", "ciudad", "X", "plazas", "2", "precioNoche", "10");
        assertEquals(400, repetido.statusCode());
        assertTrue(repetido.body().contains("Ya existe un apartamento con ese nombre."), repetido.body());
        var plazas = enviarFormulario("/apartamentos/form", "nombre", "Nuevo", "ciudad", "X", "plazas", "99", "precioNoche", "10");
        assertTrue(plazas.body().contains("Las plazas deben estar entre 1 y 20."), plazas.body());
    }

    @Test
    void editarUnoQueNoExisteEsUn404YConIdMaloUn400() throws Exception {
        assertEquals(404, enviarFormulario("/apartamentos/form", "id", "99", "nombre", "X", "ciudad", "Y",
                "plazas", "2", "precioNoche", "10").statusCode());
        assertEquals(400, enviarFormulario("/apartamentos/form", "id", "x", "nombre", "X", "ciudad", "Y",
                "plazas", "2", "precioNoche", "10").statusCode());
    }
}
