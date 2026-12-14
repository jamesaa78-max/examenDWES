package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import es.dwes.apartamentos.modelo.Servicio;

class TrabajadorServiceTest extends BaseServicioTest {

    private TrabajadorService servicio() {
        return new TrabajadorService(trabajadores, servicios);
    }

    private TrabajadorDto alta(String dni) {
        return servicio().alta(" Pelayo ", "Zapico", dni, " Plaza 3 ", "ES03", new BigDecimal("10.50"));
    }

    @Test
    void altaRecortaNormalizaElDniYNoDevuelveElIban() {
        TrabajadorDto dto = alta("33333333p");
        assertEquals("Pelayo", dto.nombre());
        assertEquals("33333333P", dto.dni());
        assertEquals("Plaza 3", dto.direccion());
        assertEquals(3, servicio().listar().size());
    }

    @Test
    void elDniTieneQueTenerFormatoYNoRepetirse() {
        assertEquals("El DNI debe tener 8 cifras y una letra.", mensaje(() -> alta("123")));
        assertEquals("El DNI debe tener 8 cifras y una letra.", mensaje(() -> alta(null)));
        assertEquals("Ya existe un trabajador con ese DNI.", mensaje(() -> alta("11111111h")));
    }

    @Test
    void faltanDatosOElPrecioNoEsPositivo() {
        assertEquals("Nombre, apellidos, dirección e IBAN son obligatorios.",
                mensaje(() -> servicio().alta(" ", "Zapico", "33333333P", "Plaza 3", "ES03", BigDecimal.ONE)));
        assertEquals("El precio por hora debe ser mayor que 0.",
                mensaje(() -> servicio().alta("Pelayo", "Zapico", "33333333P", "Plaza 3", "ES03", BigDecimal.ZERO)));
    }

    @Test
    void actualizarCambiaLosDatosYElIbanEnBlancoNoSeToca() {
        servicio().actualizar(1, "Marta Isabel", "Alonso", "11111111H", "Calle 9", "  ", new BigDecimal("13.00"));
        TrabajadorDto dto = servicio().buscar(1);
        assertEquals("Marta Isabel", dto.nombre());
        assertEquals("Calle 9", dto.direccion());
        assertEquals("ES01", trabajadores.buscar(1).orElseThrow().getIbanCuenta(), "IBAN en blanco: no se cambia");
        servicio().actualizar(1, "Marta Isabel", "Alonso", "11111111H", "Calle 9", " ES77 ", new BigDecimal("13.00"));
        assertEquals("ES77", trabajadores.buscar(1).orElseThrow().getIbanCuenta());
    }

    @Test
    void actualizarValidaYElDniPuedeSerElPropioPeroNoElDeOtro() {
        servicio().actualizar(1, "Marta", "Alonso", "11111111h", "Calle 1", null, BigDecimal.TEN);   // su propio DNI
        assertEquals("Ya existe un trabajador con ese DNI.",
                mensaje(() -> servicio().actualizar(1, "Marta", "Alonso", "22222222J", "Calle 1", null, BigDecimal.TEN)));
        assertEquals("El DNI debe tener 8 cifras y una letra.",
                mensaje(() -> servicio().actualizar(1, "Marta", "Alonso", "12", "Calle 1", null, BigDecimal.TEN)));
        assertEquals("El precio por hora debe ser mayor que 0.",
                mensaje(() -> servicio().actualizar(1, "Marta", "Alonso", "11111111H", "Calle 1", null, BigDecimal.ZERO)));
        assertThrows(NoEncontradoException.class,
                () -> servicio().actualizar(99, "M", "A", "33333333P", "C", null, BigDecimal.TEN));
    }

    @Test
    void borrarSoloSiNoTieneServicios() {
        servicios.guardar(new Servicio(trabajadores.buscar(1).orElseThrow(), apartamentos.buscar(1).orElseThrow(), "Limpieza", 30));
        assertEquals("No se puede borrar un trabajador con servicios.", mensaje(() -> servicio().borrar(1)));
        servicio().borrar(2);
        assertEquals(1, servicio().listar().size());
        assertThrows(NoEncontradoException.class, () -> servicio().borrar(2));
        assertThrows(NoEncontradoException.class, () -> servicio().buscar(2));
    }
}
