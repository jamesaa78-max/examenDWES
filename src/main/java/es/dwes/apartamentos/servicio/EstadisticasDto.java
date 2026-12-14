package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTO (UT3): los tres indicadores (KPI) de la pantalla de estadísticas y los datos que los explican.
 *
 * @param ocupacionPorcentaje   % de noches ocupadas en los próximos {@code diasVentana} días (0 a 100, 1 decimal)
 * @param ingresos              suma del importe de TODAS las reservas confirmadas
 * @param costeServicios        suma del coste de TODOS los servicios
 * @param beneficio             beneficio estimado = ingresos - costeServicios (el único gasto que conocemos)
 * @param ejeY                  marcas del eje vertical de la gráfica (de 0 al tope), ajustadas al valor mayor
 * @param costeSobreIngresosPorcentaje  costeServicios / ingresos × 100 (1 decimal; 0 si no hay ingresos)
 */
public record EstadisticasDto(int apartamentos, int diasVentana, BigDecimal ocupacionPorcentaje,
                              long nochesOcupadas, BigDecimal ingresos, BigDecimal costeServicios, BigDecimal beneficio, List<BigDecimal> ejeY,
                              BigDecimal costeSobreIngresosPorcentaje, long reservasConfirmadas,
                              long reservasCanceladas, Map<String, Long> minutosPorApartamento) { }
