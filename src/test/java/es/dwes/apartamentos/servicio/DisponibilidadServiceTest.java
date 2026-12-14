package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.dao.DaoFactory;
import es.dwes.apartamentos.examen.DatosExamen;
import es.dwes.apartamentos.examen.DatosExamen.Apto;
import es.dwes.apartamentos.examen.DatosExamen.Ventana;
import es.dwes.apartamentos.modelo.Apartamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * ◆E Examen, apartado B: {@code disponibles} y {@code reservarElMasBarato} de ReservaService, con los DAO en memoria.
 *
 * <p>Los datos se leen de la base de datos del examen (ver {@link DatosExamen}). Antes de lanzarlo, carga los datos del apartado B en la página /examen.
 */
class DisponibilidadServiceTest {

    DatosExamen datos;
    DaoFactory fabrica;
    ReservaService servicio;

    @BeforeEach
    void preparar() {
        datos = DatosExamen.copia("b");
        fabrica = datos.fabrica("memoria");
        servicio = new ReservaService(fabrica.apartamentoDao(), fabrica.reservaDao());
    }

    private static List<String> nombres(List<DisponibleDto> lista) {
        return lista.stream().map(DisponibleDto::nombre).toList();
    }

    /** La primera estancia de los datos con al menos {@code minimo} apartamentos libres para 2 huéspedes. */
    private Ventana estanciaConLibres(int minimo) {
        return datos.ventanas().stream().filter(v -> datos.libres(v, 2).size() >= minimo).findFirst()
                .orElseThrow(() -> new AssertionError("Los datos cargados no dejan " + minimo + " apartamentos libres: vuelve a cargarlos"));
    }

    // --- B1 · disponibles ----------------------------------------------------------------------------------------

    @Test
    void disponiblesSonLosQueDiceLaBaseDeDatosYEnSuOrden() {
        for (Ventana v : datos.ventanas()) {
            for (int huespedes : new int[] {1, 2, 4, 6, datos.maxPlazas()}) {
                List<String> esperados = datos.libres(v, huespedes).stream().map(Apto::nombre).toList();
                assertEquals(esperados, nombres(servicio.disponibles(v.entrada(), v.salida(), huespedes)),
                        "Libres " + v + " para " + huespedes + " huéspedes (por precio y, a igual precio, por nombre)");
            }
        }
    }

    @Test
    void disponiblesLlevaNochesTotalYNochesYaVendidas() {
        Ventana v = estanciaConLibres(2);
        List<Apto> esperados = datos.libres(v, 2);
        List<DisponibleDto> libres = servicio.disponibles(v.entrada(), v.salida(), 2);
        assertEquals(esperados.size(), libres.size());
        for (int i = 0; i < libres.size(); i++) {
            DisponibleDto dto = libres.get(i);
            Apto a = esperados.get(i);
            assertEquals(a.nombre(), dto.nombre());
            assertEquals(a.ciudad(), dto.ciudad());
            assertEquals(a.plazas(), dto.plazas());
            assertEquals(v.noches(), dto.noches());
            assertEquals(0, a.precioNoche().compareTo(dto.precioNoche()), "Precio de " + a.nombre());
            assertEquals(0, a.precioNoche().multiply(BigDecimal.valueOf(v.noches())).compareTo(dto.total()),
                    "Total de " + a.nombre() + ": precio por noche × noches");
            assertEquals(datos.nochesConfirmadas(a.nombre()), dto.nochesConfirmadas(), "Noches ya vendidas de " + a.nombre());
            assertEquals(fabrica.apartamentoDao().buscarPorNombre(a.nombre()).orElseThrow().getId(), dto.apartamentoId());
        }
    }

    @Test
    void disponiblesAIgualPrecioOrdenaPorNombre() {
        fabrica.apartamentoDao().guardar(new Apartamento("Zeta de Prueba", "Oviedo", 9, new BigDecimal("1.00"), false));
        fabrica.apartamentoDao().guardar(new Apartamento("Alfa de Prueba", "Oviedo", 9, new BigDecimal("1.00"), false));
        LocalDate dia = datos.diaLibre();
        List<String> libres = nombres(servicio.disponibles(dia, dia.plusDays(2), 9));
        assertEquals(List.of("Alfa de Prueba", "Zeta de Prueba"), libres);
    }

    @Test
    void disponiblesSinNingunoDondeQuepanDevuelveUnaListaVacia() {
        Ventana v = datos.ventanas().get(0);
        assertEquals(List.of(), servicio.disponibles(v.entrada(), v.salida(), datos.maxPlazas() + 1));
    }

    @Test
    void disponiblesCompruebaLasFechasYLosHuespedes() {
        LocalDate dia = datos.diaLibre();
        assertEquals("La salida debe ser posterior a la entrada.", assertThrows(ReglaDeNegocioException.class,
                () -> servicio.disponibles(dia, dia, 2)).getMessage());
        assertThrows(ReglaDeNegocioException.class, () -> servicio.disponibles(dia, dia.minusDays(1), 2));
        assertEquals("Se reserva de 1 a 30 noches.", assertThrows(ReglaDeNegocioException.class,
                () -> servicio.disponibles(dia, dia.plusDays(31), 2)).getMessage());
        assertEquals("Tiene que haber al menos 1 huésped.", assertThrows(ReglaDeNegocioException.class,
                () -> servicio.disponibles(dia, dia.plusDays(2), 0)).getMessage());
        assertFalse(servicio.disponibles(dia, dia.plusDays(30), 1).isEmpty(), "30 noches sí se pueden pedir");
    }

    // --- B2 · reservarElMasBarato --------------------------------------------------------------------------------

    @Test
    void elMasBaratoReservaElPrimeroDeLosDisponibles() {
        Ventana v = estanciaConLibres(2);
        List<Apto> esperados = datos.libres(v, 2);
        int reservasAntes = fabrica.reservaDao().todas().size();

        ReservaDto reserva = servicio.reservarElMasBarato(v.entrada(), v.salida(), 2);

        assertEquals(esperados.get(0).nombre(), reserva.apartamento());
        assertEquals(v.entrada(), reserva.entrada());
        assertEquals(v.salida(), reserva.salida());
        assertEquals(2, reserva.huespedes());
        assertEquals("CONFIRMADA", reserva.estado());
        assertEquals(0, esperados.get(0).precioNoche().multiply(BigDecimal.valueOf(v.noches())).compareTo(reserva.importe()));
        assertEquals(reservasAntes + 1, fabrica.reservaDao().todas().size(), "La reserva se guarda");
        assertFalse(nombres(servicio.disponibles(v.entrada(), v.salida(), 2)).contains(esperados.get(0).nombre()),
                "El apartamento reservado deja de estar libre");
    }

    @Test
    void elMasBaratoDosVecesSeguidasReservaElSiguiente() {
        Ventana v = estanciaConLibres(2);
        List<Apto> esperados = datos.libres(v, 2);
        servicio.reservarElMasBarato(v.entrada(), v.salida(), 2);
        assertEquals(esperados.get(1).nombre(), servicio.reservarElMasBarato(v.entrada(), v.salida(), 2).apartamento());
    }

    @Test
    void elMasBaratoSinNingunoLibreLoDiceYNoReserva() {
        Ventana v = datos.ventanas().get(0);
        int huespedes = datos.maxPlazas() + 1;
        int reservasAntes = fabrica.reservaDao().todas().size();
        ReglaDeNegocioException error = assertThrows(ReglaDeNegocioException.class,
                () -> servicio.reservarElMasBarato(v.entrada(), v.salida(), huespedes));
        assertEquals("No queda ningún apartamento libre para esas fechas y esos huéspedes.", error.getMessage());
        assertEquals(reservasAntes, fabrica.reservaDao().todas().size());
    }

    @Test
    void elMasBaratoCompruebaLasFechasYLosHuespedes() {
        LocalDate dia = datos.diaLibre();
        assertEquals("La salida debe ser posterior a la entrada.", assertThrows(ReglaDeNegocioException.class,
                () -> servicio.reservarElMasBarato(dia, dia, 2)).getMessage());
        assertEquals("Tiene que haber al menos 1 huésped.", assertThrows(ReglaDeNegocioException.class,
                () -> servicio.reservarElMasBarato(dia, dia.plusDays(2), 0)).getMessage());
        assertTrue(fabrica.reservaDao().todas().stream().noneMatch(r -> r.getEntrada().equals(dia)));
    }
}
