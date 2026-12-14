package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;

/** DTO (UT3): un servicio con los nombres del trabajador y del apartamento (y sus ids) y el coste ya calculado. */
public record ServicioDto(Long id, Long trabajadorId, String trabajador, Long apartamentoId, String apartamento,
                          String nombreServicio, int minutos, BigDecimal coste) { }
