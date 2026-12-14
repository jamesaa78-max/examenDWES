package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** El formulario de trabajadores (crear y editar), de punta a punta. Se repite con los tres modos de datos. */
class TrabajadorFormWebTest extends BaseServletTest {

    private static final String[] ALTA = {"nombre", "Pelayo", "apellidos", "Zapico", "dni", "33333333p",
            "direccion", "Plaza 3", "iban", "ES0000000000000000000003", "precioHora", "10.50"};

    @Test
    void elFormularioDeEdicionVieneRellenoSinElIban() throws Exception {
        String html = get("/trabajadores/form?id=1").body();
        assertTrue(html.contains("Editar trabajador"), html);
        assertTrue(html.contains("value=\"Marta\"") && html.contains("value=\"Alonso Pérez\""), html);
        assertTrue(html.contains("value=\"11111111H\"") && html.contains("value=\"12.00\""), html);
        assertFalse(html.contains("ES0000000000000000000001"), "El IBAN no llega a la vista");
        assertTrue(get("/trabajadores/form").body().contains("Nuevo trabajador"));
    }

    @Test
    void unIdMaloEsUn400YUnoInexistenteUn404() throws Exception {
        assertEquals(400, get("/trabajadores/form?id=x").statusCode());
        assertEquals(404, get("/trabajadores/form?id=99").statusCode());
    }

    @Test
    void unaAltaCorrectaGuardaYRedirige() throws Exception {
        var respuesta = enviarFormulario("/trabajadores/form", ALTA);
        assertEquals(302, respuesta.statusCode());
        assertTrue(respuesta.headers().firstValue("Location").orElse("").endsWith("/trabajadores?ok=guardado"));
        assertEquals(3, trabajadores().listar().size());
        assertEquals("33333333P", trabajadores().listar().get(2).dni());
    }

    @Test
    void editarCambiaLosDatosYSinIbanNoLoTocaSinCrearOtro() throws Exception {
        var respuesta = enviarFormulario("/trabajadores/form", "id", "2", "nombre", "Luis Miguel", "apellidos", "Blanco Gil",
                "dni", "22222222J", "direccion", "Calle Nueva 5", "iban", "", "precioHora", "16.00");
        assertEquals(302, respuesta.statusCode());
        assertEquals(2, trabajadores().listar().size());
        var editado = trabajadores().buscar(2);
        assertEquals("Luis Miguel", editado.nombre());
        assertEquals("Calle Nueva 5", editado.direccion());
        assertEquals(0, new java.math.BigDecimal("16.00").compareTo(editado.precioHora()));
    }

    @Test
    void conErroresDeFormaMuestraTodosLosMensajes() throws Exception {
        var respuesta = enviarFormulario("/trabajadores/form", "nombre", "", "apellidos", "", "dni", "", "direccion", "",
                "iban", "", "precioHora", "mucho");
        assertEquals(400, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("El nombre es obligatorio."), html);
        assertTrue(html.contains("El DNI es obligatorio."), html);
        assertTrue(html.contains("El IBAN es obligatorio."), html);
        assertTrue(html.contains("El precio por hora debe ser un número"), html);
    }

    @Test
    void alEditarElIbanEnBlancoNoEsUnError() throws Exception {
        var respuesta = enviarFormulario("/trabajadores/form", "id", "1", "nombre", "Marta", "apellidos", "Alonso Pérez",
                "dni", "11111111H", "direccion", "X", "iban", "", "precioHora", "12");
        assertEquals(302, respuesta.statusCode());
    }

    @Test
    void unDniRepetidoOMalFormadoMuestraElMensajeDelServicio() throws Exception {
        var repetido = enviarFormulario("/trabajadores/form", "nombre", "X", "apellidos", "Y", "dni", "11111111h",
                "direccion", "Z", "iban", "ES1", "precioHora", "9");
        assertEquals(400, repetido.statusCode());
        assertTrue(repetido.body().contains("Ya existe un trabajador con ese DNI."), repetido.body());
        var malo = enviarFormulario("/trabajadores/form", "nombre", "X", "apellidos", "Y", "dni", "123",
                "direccion", "Z", "iban", "ES1", "precioHora", "9");
        assertTrue(malo.body().contains("El DNI debe tener 8 cifras y una letra."), malo.body());
    }

    @Test
    void editarUnoQueNoExisteEsUn404() throws Exception {
        assertEquals(404, enviarFormulario("/trabajadores/form", "id", "99", "nombre", "X", "apellidos", "Y",
                "dni", "33333333P", "direccion", "Z", "iban", "", "precioHora", "9").statusCode());
    }
}
