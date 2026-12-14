package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO (UT3): una reserva con el nombre del apartamento (no el apartamento entero) y el importe ya calculado. */
public record ReservaDto(Long id, Long apartamentoId, String apartamento, LocalDate entrada, LocalDate salida,
                         int huespedes, long noches, String estado, BigDecimal importe) { }
