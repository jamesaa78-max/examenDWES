package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import es.dwes.apartamentos.modelo.Reserva;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MapperTest extends BaseServicioTest {

    @Test
    void laReservaLlevaNochesImporteYElNombreDelApartamento() {
        ReservaDto dto = Mapper.aDto(new Reserva(apartamentos.buscar(2).orElseThrow(), dic(1), dic(5), 3));
        assertEquals("Cabaña del Pico", dto.apartamento());
        assertEquals(4, dto.noches());
        assertEquals(0, new BigDecimal("480.00").compareTo(dto.importe()));
    }

    @Test
    void elTrabajadorNoLlevaElIban() {
        TrabajadorDto dto = Mapper.aDto(trabajadores.buscar(1).orElseThrow());
        assertEquals("Marta", dto.nombre());
        assertEquals(0, java.util.Arrays.stream(TrabajadorDto.class.getRecordComponents())
                .filter(c -> c.getName().toLowerCase().contains("iban")).count());
    }
}
