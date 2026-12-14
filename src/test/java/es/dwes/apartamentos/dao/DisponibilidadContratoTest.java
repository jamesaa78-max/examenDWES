package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.examen.DatosExamen;
import es.dwes.apartamentos.examen.DatosExamen.Apto;
import es.dwes.apartamentos.examen.DatosExamen.Ventana;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * ◆E Examen, apartado A: {@code apartamentosOcupados} y {@code nochesConfirmadas} de ReservaDao.
 *
 * <p>Los datos no están escritos aquí: se leen de la base de datos del examen (ver {@link DatosExamen}), y lo que
 * tiene que devolver cada método se calcula a partir de ellos. Antes de lanzarlo, carga los datos del apartado A en la página /examen.
 */
abstract class DisponibilidadContratoTest {

    abstract String modo();

    DatosExamen datos;
    DaoFactory fabrica;
    ApartamentoDao apartamentos;
    ReservaDao reservas;

    @BeforeEach
    void preparar() {
        datos = DatosExamen.copia("a");
        fabrica = datos.fabrica(modo());
        apartamentos = fabrica.apartamentoDao();
        reservas = fabrica.reservaDao();
    }

    @AfterEach
    void cerrar() {
        if (fabrica != null) {
            fabrica.close();
        }
    }

    private static List<String> nombres(List<Apartamento> lista) {
        return lista.stream().map(Apartamento::getNombre).toList();
    }

    @Test
    void losOcupadosDeCadaEstanciaSonLosQueDiceLaBaseDeDatos() {
        int conOcupados = 0;
        for (Ventana v : datos.ventanas()) {
            List<String> esperados = datos.ocupados(v);
            assertEquals(esperados, nombres(reservas.apartamentosOcupados(v.entrada(), v.salida())),
                    "Apartamentos ocupados " + v + " (sin repetir y por nombre)");
            conOcupados += esperados.isEmpty() ? 0 : 1;
        }
        assertTrue(conOcupados > 0, "Los datos cargados no tienen reservas confirmadas: vuelve a cargarlos");
    }

    @Test
    void unApartamentoConVariasReservasEnLasFechasSaleUnaSolaVez() {
        LocalDate primera = datos.reservas().stream().map(DatosExamen.Res::entrada).min(LocalDate::compareTo).orElseThrow();
        LocalDate ultima = datos.reservas().stream().map(DatosExamen.Res::salida).max(LocalDate::compareTo).orElseThrow();
        Ventana todo = new Ventana(primera, ultima);
        List<String> ocupados = nombres(reservas.apartamentosOcupados(todo.entrada(), todo.salida()));
        assertEquals(ocupados.stream().distinct().toList(), ocupados, "Hay apartamentos repetidos");
        assertEquals(datos.ocupados(todo), ocupados);
    }

    @Test
    void losOcupadosLleganConTodosSusDatos() {
        for (Ventana v : datos.ventanas()) {
            for (Apartamento a : reservas.apartamentosOcupados(v.entrada(), v.salida())) {
                Apto esperado = datos.apartamento(a.getNombre());
                assertEquals(esperado.ciudad(), a.getCiudad());
                assertEquals(esperado.plazas(), a.getPlazas());
                assertEquals(0, esperado.precioNoche().compareTo(a.getPrecioNoche()), "Precio de " + a.getNombre());
                assertEquals(apartamentos.buscarPorNombre(a.getNombre()).orElseThrow().getId(), a.getId());
            }
        }
    }

    @Test
    void unaReservaNuevaOcupaSoloSusNochesYDejaDeOcuparAlCancelarla() {
        Apartamento nuevo = apartamentos.guardar(new Apartamento("Casa de Prueba", "Oviedo", 2, new BigDecimal("50.00"), false));
        LocalDate dia = datos.diaLibre();
        Reserva reserva = reservas.guardar(new Reserva(nuevo, dia, dia.plusDays(3), 2));

        assertEquals(List.of("Casa de Prueba"), nombres(reservas.apartamentosOcupados(dia.plusDays(2), dia.plusDays(5))));
        assertEquals(List.of("Casa de Prueba"), nombres(reservas.apartamentosOcupados(dia.minusDays(1), dia.plusDays(1))));
        assertEquals(List.of(), reservas.apartamentosOcupados(dia.plusDays(3), dia.plusDays(5)),
                "Quien entra el día que el otro sale no se pisa con él");
        assertEquals(List.of(), reservas.apartamentosOcupados(dia.minusDays(2), dia),
                "Quien sale el día que el otro entra no se pisa con él");

        reserva.setEstado(EstadoReserva.CANCELADA);
        reservas.actualizar(reserva);
        assertEquals(List.of(), reservas.apartamentosOcupados(dia, dia.plusDays(3)), "Una reserva cancelada no ocupa");
    }

    @Test
    void lasNochesConfirmadasDeCadaApartamentoSonLasQueDiceLaBaseDeDatos() {
        long total = 0;
        for (Apto a : datos.apartamentos()) {
            long id = apartamentos.buscarPorNombre(a.nombre()).orElseThrow().getId();
            assertEquals(datos.nochesConfirmadas(a.nombre()), reservas.nochesConfirmadas(id),
                    "Noches confirmadas de " + a.nombre());
            total += datos.nochesConfirmadas(a.nombre());
        }
        assertTrue(total > 0, "Los datos cargados no tienen reservas confirmadas: vuelve a cargarlos");
    }

    @Test
    void sinReservasConfirmadasLasNochesSonCero() {
        Apartamento nuevo = apartamentos.guardar(new Apartamento("Casa de Prueba", "Oviedo", 2, new BigDecimal("50.00"), false));
        assertEquals(0, reservas.nochesConfirmadas(nuevo.getId()), "Un apartamento sin reservas");
        LocalDate dia = datos.diaLibre();
        Reserva reserva = reservas.guardar(new Reserva(nuevo, dia, dia.plusDays(4), 1));
        assertEquals(4, reservas.nochesConfirmadas(nuevo.getId()));
        reserva.setEstado(EstadoReserva.CANCELADA);
        reservas.actualizar(reserva);
        assertEquals(0, reservas.nochesConfirmadas(nuevo.getId()), "Solo con una reserva cancelada");
        assertEquals(0, reservas.nochesConfirmadas(987_654L), "Un apartamento que no existe");
    }

    @Test
    void losDosMetodosEstanEscritosEnEstaClaseYNoHeredadosDeLaInterfaz() throws Exception {
        Class<?> clase = reservas.getClass();
        assertFalse(clase.getMethod("apartamentosOcupados", LocalDate.class, LocalDate.class).isDefault(),
                clase.getSimpleName() + " tiene que escribir su propio apartamentosOcupados");
        assertFalse(clase.getMethod("nochesConfirmadas", long.class).isDefault(),
                clase.getSimpleName() + " tiene que escribir su propio nochesConfirmadas");
    }
}
