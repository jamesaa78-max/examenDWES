package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;

/** DTO (UT3): un trabajador SIN su IBAN. Los datos bancarios no salen de la capa de servicio. */
public record TrabajadorDto(Long id, String nombre, String apellidos, String dni, String direccion,
                            BigDecimal precioHora) { }
