package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;

/**
 * DTO: un apartamento libre para unas fechas, con lo que costaría la estancia ({@code total} = precio por noche ×
 * noches) y las noches que ya tiene vendidas ({@code nochesConfirmadas}). Ya está hecho.
 */
public record DisponibleDto(Long apartamentoId, String nombre, String ciudad, int plazas, BigDecimal precioNoche,
                            long noches, BigDecimal total, long nochesConfirmadas) { }
