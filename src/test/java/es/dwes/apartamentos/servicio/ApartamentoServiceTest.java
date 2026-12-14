package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import es.dwes.apartamentos.modelo.Servicio;

class ApartamentoServiceTest extends BaseServicioTest {

    private ApartamentoService servicio() {
        return new ApartamentoService(apartamentos, reservas, servicios);
    }

    @Test
    void listarSinFiltroDaTodosYConCiudadFiltra() {
        assertEquals(2, servicio().listar(null).size());
        assertEquals(2, servicio().listar("  ").size());
        assertEquals(List.of("Cabaña del Pico"), servicio().listar(" Llanes ").stream().map(ApartamentoDto::nombre).toList());
    }

    @Test
    void buscarUnoQueNoExisteEsNoEncontrado() {
        assertEquals("Casa del Río", servicio().buscar(1).nombre());
        assertThrows(NoEncontradoException.class, () -> servicio().buscar(99));
    }

    @Test
    void cerrarCancelaLasConfirmadasYDevuelveCuantas() {
        reservas.guardar(new Reserva(apartamentos.buscar(1).orElseThrow(), dic(1), dic(3), 2));
        reservas.guardar(new Reserva(apartamentos.buscar(1).orElseThrow(), dic(5), dic(7), 2));
        Reserva otro = reservas.guardar(new Reserva(apartamentos.buscar(2).orElseThrow(), dic(5), dic(7), 2));
        assertEquals(2, servicio().cerrar(1));
        assertEquals(EstadoReserva.CONFIRMADA, otro.getEstado());
        assertEquals(0, servicio().cerrar(1), "Cerrarlo otra vez no cancela nada más");
    }

    @Test
    void cerrarUnoQueNoExisteEsNoEncontrado() {
        assertThrows(NoEncontradoException.class, () -> servicio().cerrar(99));
    }

    @Test
    void crearGuardaConLosDatosRecortados() {
        ApartamentoDto dto = servicio().crear(" Hórreo ", " Cudillero ", 2, new BigDecimal("75.50"), true);
        assertEquals("Hórreo", dto.nombre());
        assertEquals("Cudillero", dto.ciudad());
        assertEquals(2, dto.plazas());
        assertEquals(3, servicio().listar(null).size());
    }

    @Test
    void crearValidaLosDatos() {
        assertEquals("El nombre es obligatorio.", mensaje(() -> servicio().crear(" ", "X", 2, BigDecimal.TEN, false)));
        assertEquals("La ciudad es obligatoria.", mensaje(() -> servicio().crear("X", null, 2, BigDecimal.TEN, false)));
        assertEquals("Las plazas deben estar entre 1 y 20.", mensaje(() -> servicio().crear("X", "Y", 0, BigDecimal.TEN, false)));
        assertEquals("Las plazas deben estar entre 1 y 20.", mensaje(() -> servicio().crear("X", "Y", 21, BigDecimal.TEN, false)));
        assertEquals("El precio por noche debe ser mayor que 0.", mensaje(() -> servicio().crear("X", "Y", 2, BigDecimal.ZERO, false)));
        assertEquals("Ya existe un apartamento con ese nombre.", mensaje(() -> servicio().crear("Casa del Río", "Y", 2, BigDecimal.TEN, false)));
    }

    @Test
    void actualizarCambiaLosDatosYPermiteConservarSuPropioNombre() {
        ApartamentoDto dto = servicio().actualizar(1, "Casa del Río", "Ribadesella", 3, new BigDecimal("80.00"), false);
        assertEquals("Ribadesella", dto.ciudad());
        assertEquals(3, servicio().buscar(1).plazas());
        assertEquals("Ya existe un apartamento con ese nombre.",
                mensaje(() -> servicio().actualizar(1, "Cabaña del Pico", "X", 2, BigDecimal.TEN, false)));
        assertThrows(NoEncontradoException.class, () -> servicio().actualizar(99, "X", "Y", 2, BigDecimal.TEN, false));
    }

    @Test
    void unaValidacionQueFallaNoCambiaNada() {
        mensaje(() -> servicio().actualizar(1, "Casa del Río", "Ribadesella", 99, BigDecimal.TEN, false));
        assertEquals("Cangas de Onís", servicio().buscar(1).ciudad());
    }

    @Test
    void borrarSoloSiNoTieneReservasNiServicios() {
        reservas.guardar(new Reserva(apartamentos.buscar(1).orElseThrow(), dic(1), dic(3), 2));
        servicios.guardar(new Servicio(trabajadores.buscar(1).orElseThrow(), apartamentos.buscar(2).orElseThrow(), "Limpieza", 30));
        assertEquals("No se puede borrar un apartamento con reservas o servicios.", mensaje(() -> servicio().borrar(1)));
        assertEquals("No se puede borrar un apartamento con reservas o servicios.", mensaje(() -> servicio().borrar(2)));
        servicio().crear("Alameda", "Llanes", 3, BigDecimal.TEN, false);
        servicio().borrar(3);
        assertEquals(2, servicio().listar(null).size());
        assertThrows(NoEncontradoException.class, () -> servicio().borrar(3));
    }
}
