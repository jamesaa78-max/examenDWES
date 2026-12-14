package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import es.dwes.apartamentos.modelo.Servicio;
import org.junit.jupiter.api.Test;

class ServicioMinutosServiceTest extends BaseServicioTest {

    @Test
    void minutosPorApartamentoAgrupaYSuma() {
        servicios.guardar(new Servicio(trabajadores.buscar(1).orElseThrow(), apartamentos.buscar(1).orElseThrow(), "Limpieza", 90));
        servicios.guardar(new Servicio(trabajadores.buscar(2).orElseThrow(), apartamentos.buscar(1).orElseThrow(), "Llaves", 20));
        var servicio = new ServicioService(trabajadores, apartamentos, servicios);
        assertEquals(110L, servicio.minutosPorApartamento().get("Casa del Río"));
    }
}
