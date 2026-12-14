package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;

/** DTO (UT3): lo que la pantalla necesita saber de un apartamento. */
public record ApartamentoDto(Long id, String nombre, String ciudad, int plazas,
                             BigDecimal precioNoche, boolean petFriendly) { }
