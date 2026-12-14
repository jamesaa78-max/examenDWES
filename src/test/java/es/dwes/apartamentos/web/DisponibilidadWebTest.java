package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.dao.DaoFactory;
import es.dwes.apartamentos.examen.DatosExamen;
import es.dwes.apartamentos.examen.DatosExamen.Apto;
import es.dwes.apartamentos.examen.DatosExamen.Ventana;
import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.ReservaService;
import jakarta.servlet.ServletContext;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import org.apache.catalina.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * ◆E Examen, apartado C: el controlador de {@code /disponibilidad}, con los datos en modo "memoria".
 *
 * <p>El servidor arranca en modo memoria y el test le pone los datos del examen (ver {@link DatosExamen}): lo que
 * tiene que salir en la página se calcula con esos datos. El servicio que usa el servidor en este test es uno de
 * prueba ({@link ServicioDePrueba}), no el tuyo: así este apartado <b>no depende de tu apartado A ni de tu B</b>.
 * Lo único que hace falta es que {@code disponibles} y {@code reservarElMasBarato} estén declarados en
 * {@code ReservaService} (aunque sea con un {@code throw}), para que tu controlador compile. Antes de lanzarlo, carga los datos del apartado C en la página /examen.
 */
class DisponibilidadWebTest extends BaseServletTest {

    DatosExamen datos;

    /** La clase base llama a este método justo antes de arrancar el servidor: se aprovecha para leer los datos. */
    @Override
    final String modo() {
        datos = DatosExamen.copia("c");
        return "memoria";
    }

    /** Con el servidor ya arrancado, cambia sus servicios por otros con los datos del examen (en memoria). */
    @BeforeEach
    void ponerLosDatosDelExamen() throws Exception {
        DaoFactory fabrica = datos.fabrica("memoria");
        Field campo = BaseServletTest.class.getDeclaredField("contexto");
        campo.setAccessible(true);
        ServletContext aplicacion = ((Context) campo.get(this)).getServletContext();
        aplicacion.setAttribute("apartamentoService",
                new ApartamentoService(fabrica.apartamentoDao(), fabrica.reservaDao(), fabrica.servicioDao()));
        aplicacion.setAttribute("reservaService", new ServicioDePrueba(fabrica.apartamentoDao(), fabrica.reservaDao()));
    }

    private static String ruta(Ventana v, int huespedes) {
        return "/disponibilidad?entrada=" + v.entrada() + "&salida=" + v.salida() + "&huespedes=" + huespedes;
    }

    private static int filas(String html) {
        return html.split("<tr class=\"disponible\"", -1).length - 1;
    }

    /** Las tres primeras estancias de los datos con al menos {@code minimo} apartamentos libres para 2 huéspedes. */
    private List<Ventana> estanciasConLibres(int minimo) {
        List<Ventana> lista = datos.ventanas().stream().filter(v -> datos.libres(v, 2).size() >= minimo).limit(3).toList();
        assertFalse(lista.isEmpty(), "Los datos cargados no dejan " + minimo + " apartamentos libres: vuelve a cargarlos");
        return lista;
    }

    private long idDe(String nombre) {
        return apartamentos().listar(null).stream().filter(a -> a.nombre().equals(nombre)).findFirst().orElseThrow().id();
    }

    // --- C1 · GET ------------------------------------------------------------------------------------------------

    @Test
    void elFormularioSinParametrosNoBuscaNada() throws Exception {
        var respuesta = get("/disponibilidad");
        assertEquals(200, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("name=\"entrada\""), html);
        assertEquals(0, filas(html), html);
        assertFalse(html.contains("No hay apartamentos libres"), "Sin buscar no se dice que no hay: " + html);
        assertFalse(html.contains("class=\"error\""), "Sin buscar no hay errores: " + html);
    }

    @Test
    void buscarListaLosLibresQueDiceLaBaseDeDatosYEnSuOrden() throws Exception {
        for (Ventana v : estanciasConLibres(2)) {
            List<Apto> esperados = datos.libres(v, 2);
            var respuesta = get(ruta(v, 2));
            assertEquals(200, respuesta.statusCode(), "Buscar " + v);
            String html = respuesta.body();
            assertEquals(esperados.size(), filas(html), "Libres " + v + ": " + html);
            int desde = -1;
            for (Apto a : esperados) {
                int posicion = html.indexOf("<td>" + DatosExamen.comoHtml(a.nombre()) + "</td>");
                assertTrue(posicion > desde, a.nombre() + " no está, o no está en su sitio (por precio y nombre), " + v + ": " + html);
                desde = posicion;
                String total = a.precioNoche().multiply(BigDecimal.valueOf(v.noches())).toPlainString() + " €";
                assertTrue(html.contains(total), "Falta el total de " + a.nombre() + " (" + total + "): " + html);
            }
            assertTrue(html.contains("value=\"" + v.entrada() + "\""), "El formulario conserva la entrada: " + html);
        }
    }

    @Test
    void buscarEscribeLosNombresSinQueSeCuelenEtiquetas() throws Exception {
        apartamentos().crear("<b>Mirador</b> & Cía", "Oviedo", 2, new BigDecimal("1.00"), false);
        Ventana v = new Ventana(datos.diaLibre(), datos.diaLibre().plusDays(2));
        String html = get(ruta(v, 2)).body();
        assertTrue(html.contains("&lt;b&gt;Mirador&lt;/b&gt; &amp; Cía"), html);
        assertFalse(html.contains("<b>Mirador</b>"), html);
    }

    @Test
    void buscarSinNingunoLibreLoDice() throws Exception {
        var respuesta = get(ruta(datos.ventanas().get(0), datos.maxPlazas() + 1));
        assertEquals(200, respuesta.statusCode());
        assertEquals(0, filas(respuesta.body()));
        assertTrue(respuesta.body().contains("No hay apartamentos libres"), respuesta.body());
    }

    @Test
    void buscarConErroresDeFormaEsUn400ConTodosLosMensajes() throws Exception {
        var respuesta = get("/disponibilidad?entrada=ayer&salida=&huespedes=%3Ci%3Edos%3C%2Fi%3E");
        assertEquals(400, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("La entrada no es válida (AAAA-MM-DD)."), html);
        assertTrue(html.contains("La salida es obligatoria."), html);
        assertTrue(html.contains("Los huéspedes deben ser un número."), html);
        assertTrue(html.contains("&lt;i&gt;dos&lt;/i&gt;"), "El formulario conserva lo escrito: " + html);
        assertEquals(0, filas(html), html);
        assertFalse(html.contains("No hay apartamentos libres"), "Con errores no se ha buscado: " + html);

        assertEquals(400, get("/disponibilidad?entrada=2027-01-04").statusCode(), "Con un solo dato faltan los otros dos");
    }

    @Test
    void buscarRompiendoUnaReglaEsUn400ConSuMensaje() throws Exception {
        var respuesta = get("/disponibilidad?entrada=2027-01-08&salida=2027-01-04&huespedes=2");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("La salida debe ser posterior a la entrada."), respuesta.body());
        assertEquals(0, filas(respuesta.body()));
    }

    // --- C2 · POST -----------------------------------------------------------------------------------------------

    @Test
    void reservarGuardaLaDelMasBaratoYRedirigeASusReservas() throws Exception {
        Ventana v = estanciasConLibres(2).get(0);
        List<Apto> esperados = datos.libres(v, 2);
        long id = idDe(esperados.get(0).nombre());
        int antes = reservas().delApartamento(id).size();

        var respuesta = enviarFormulario("/disponibilidad", "entrada", v.entrada().toString(),
                "salida", " " + v.salida() + " ", "huespedes", "2");

        assertEquals(302, respuesta.statusCode());
        assertTrue(respuesta.headers().firstValue("Location").orElse("").endsWith("/apartamentos/reservas?apartamento=" + id),
                "La redirección lleva el contexto de la aplicación y el id del apartamento reservado (" + id + "): "
                        + respuesta.headers().firstValue("Location").orElse("(sin Location)"));
        assertEquals(antes + 1, reservas().delApartamento(id).size(), "La reserva se guarda");

        String html = get(ruta(v, 2)).body();
        assertEquals(esperados.size() - 1, filas(html), "El reservado ya no sale como libre: " + html);
        assertTrue(html.contains("<td>" + DatosExamen.comoHtml(esperados.get(1).nombre()) + "</td>"), html);
    }

    @Test
    void reservarSinNingunoLibreEsUn400ConElMensajeYNoGuarda() throws Exception {
        Ventana v = datos.ventanas().get(0);
        int huespedes = datos.maxPlazas() + 1;
        int antes = reservas().todas().size();
        var respuesta = enviarFormulario("/disponibilidad", "entrada", v.entrada().toString(),
                "salida", v.salida().toString(), "huespedes", String.valueOf(huespedes));
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("No queda ningún apartamento libre para esas fechas y esos huéspedes."), respuesta.body());
        assertEquals(antes, reservas().todas().size());
    }

    @Test
    void reservarConErroresDeFormaEsUn400ConLosMensajesYNoGuarda() throws Exception {
        int antes = reservas().todas().size();
        var respuesta = enviarFormulario("/disponibilidad", "entrada", "", "salida", "mañana", "huespedes", "");
        assertEquals(400, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("La entrada es obligatoria."), html);
        assertTrue(html.contains("La salida no es válida (AAAA-MM-DD)."), html);
        assertTrue(html.contains("El número de huéspedes es obligatorio."), html);
        assertEquals(400, enviarFormulario("/disponibilidad", "entrada", "2027-01-04").statusCode());
        assertEquals(antes, reservas().todas().size());
    }

    @Test
    void reservarRompiendoUnaReglaEsUn400ConSuMensaje() throws Exception {
        var respuesta = enviarFormulario("/disponibilidad", "entrada", "2027-01-04", "salida", "2027-03-04", "huespedes", "2");
        assertEquals(400, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Se reserva de 1 a 30 noches."), respuesta.body());
    }

    /**
     * Servicio de prueba: responde a las dos preguntas del buscador sin usar tu código de los apartados A y B.
     * El controlador no nota la diferencia: lo recibe del contexto con el nombre {@code reservaService}.
     */
    static class ServicioDePrueba extends ReservaService {

        private final es.dwes.apartamentos.dao.ApartamentoDao apartamentos;
        private final es.dwes.apartamentos.dao.ReservaDao reservas;

        ServicioDePrueba(es.dwes.apartamentos.dao.ApartamentoDao apartamentos, es.dwes.apartamentos.dao.ReservaDao reservas) {
            super(apartamentos, reservas);
            this.apartamentos = apartamentos;
            this.reservas = reservas;
        }

        public List<es.dwes.apartamentos.servicio.DisponibleDto> disponibles(java.time.LocalDate entrada,
                java.time.LocalDate salida, int huespedes) {
            if (!salida.isAfter(entrada)) {
                throw new es.dwes.apartamentos.servicio.ReglaDeNegocioException("La salida debe ser posterior a la entrada.");
            }
            long noches = java.time.temporal.ChronoUnit.DAYS.between(entrada, salida);
            if (noches < 1 || noches > 30) {
                throw new es.dwes.apartamentos.servicio.ReglaDeNegocioException("Se reserva de 1 a 30 noches.");
            }
            if (huespedes < 1) {
                throw new es.dwes.apartamentos.servicio.ReglaDeNegocioException("Tiene que haber al menos 1 huésped.");
            }
            List<es.dwes.apartamentos.modelo.Apartamento> libres = new java.util.ArrayList<>();
            for (es.dwes.apartamentos.modelo.Apartamento a : apartamentos.todos()) {
                if (a.getPlazas() >= huespedes && reservas.confirmadasQueSolapan(a.getId(), entrada, salida).isEmpty()) {
                    libres.add(a);
                }
            }
            libres.sort(java.util.Comparator.comparing(es.dwes.apartamentos.modelo.Apartamento::getPrecioNoche)
                    .thenComparing(es.dwes.apartamentos.modelo.Apartamento::getNombre));
            List<es.dwes.apartamentos.servicio.DisponibleDto> lista = new java.util.ArrayList<>();
            for (es.dwes.apartamentos.modelo.Apartamento a : libres) {
                long vendidas = 0;
                for (es.dwes.apartamentos.modelo.Reserva r : reservas.delApartamento(a.getId())) {
                    if (r.getEstado() == es.dwes.apartamentos.modelo.EstadoReserva.CONFIRMADA) {
                        vendidas += r.noches();
                    }
                }
                lista.add(new es.dwes.apartamentos.servicio.DisponibleDto(a.getId(), a.getNombre(), a.getCiudad(), a.getPlazas(),
                        a.getPrecioNoche(), noches, a.getPrecioNoche().multiply(BigDecimal.valueOf(noches)), vendidas));
            }
            return lista;
        }

        public es.dwes.apartamentos.servicio.ReservaDto reservarElMasBarato(java.time.LocalDate entrada,
                java.time.LocalDate salida, int huespedes) {
            List<es.dwes.apartamentos.servicio.DisponibleDto> libres = disponibles(entrada, salida, huespedes);
            if (libres.isEmpty()) {
                throw new es.dwes.apartamentos.servicio.ReglaDeNegocioException(
                        "No queda ningún apartamento libre para esas fechas y esos huéspedes.");
            }
            return reservar(libres.get(0).apartamentoId(), entrada, salida, huespedes);
        }
    }
}
