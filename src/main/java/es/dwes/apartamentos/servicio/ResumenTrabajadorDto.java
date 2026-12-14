package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;
import java.util.List;

/** DTO (UT3): lo que ha hecho un trabajador y cuánto se le debe. */
public record ResumenTrabajadorDto(String trabajador, List<ServicioDto> servicios,
                                   int minutosTotales, BigDecimal costeTotal) { }
