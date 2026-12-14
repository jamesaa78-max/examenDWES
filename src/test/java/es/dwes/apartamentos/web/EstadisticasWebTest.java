package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * La pantalla de estadísticas con los datos de prueba de Arranque: 3 apartamentos; reservas de 3 noches (90 €/noche)
 * y 2 noches (120 €/noche), las dos dentro de los próximos 30 días; servicios por 18,00 + 9,00 + 5,00 €.
 */
class EstadisticasWebTest extends BaseServletTest {

    @Test
    void muestraLosTresIndicadoresConSusValores() throws Exception {
        var respuesta = get("/estadisticas");
        assertEquals(200, respuesta.statusCode());
        String html = respuesta.body();
        assertTrue(html.contains("id=\"kpi-ocupacion\">5.6 %"), "5 noches de 3 × 30: " + html);
        assertTrue(html.contains("id=\"kpi-ingresos\">510.00 €"), "3 × 90 + 2 × 120: " + html);
        assertTrue(html.contains("id=\"kpi-coste\">6.3 %"), "32 € de 510 €: " + html);
        assertTrue(html.contains("2 reservas confirmadas"), html);
    }

    @Test
    void ultimaSeccionBeneficioEstimadoIngresosMenosGastos() throws Exception {
        String html = get("/estadisticas").body();
        assertTrue(html.contains("Beneficio estimado"), html);
        assertTrue(html.contains("id=\"res-ingresos\">510.00 €"), html);
        assertTrue(html.contains("id=\"res-gastos\">− 32.00 €"), html);
        assertTrue(html.contains("id=\"res-beneficio\">478.00 €"), "510 − 32: " + html);
        assertTrue(html.indexOf("Beneficio estimado") > html.indexOf("Tiempo de servicios por apartamento"),
                "Debe ser la última sección");
    }

    @Test
    void laGraficaDelBeneficioEstaALaDerechaDeLaTabla() throws Exception {
        String html = get("/estadisticas").body();
        int tabla = html.indexOf("class=\"tarjeta resultado\"");
        int grafica = html.indexOf("id=\"grafica-beneficio\"");
        assertTrue(tabla > 0 && grafica > tabla, "La gráfica sigue a la tabla (en columna a su derecha)");
        assertTrue(html.contains("barra-v ingresos\" style=\"height: 85"), "510 sobre un eje de 600: " + html);
        assertTrue(html.contains("barra-v gastos\" style=\"height: 5.3"), "32 sobre un eje de 600: " + html);
    }

    @Test
    void laGraficaTieneEjeAjustadoAlValorMayor() throws Exception {
        String html = get("/estadisticas").body();
        for (String marca : new String[] {"0", "200", "400", "600"}) {
            assertTrue(html.contains("<span class=\"tick\">" + marca + "</span>"), "Falta la marca " + marca + ": " + html);
        }
        assertTrue(!html.contains("<span class=\"tick\">800</span>"), "El eje acaba en 600, no más arriba");
    }

    @Test
    void lasTildesDelMenuYDeLosFragmentosSalenBien() throws Exception {
        String html = get("/estadisticas").body();
        assertTrue(html.contains("Estadísticas") && html.contains("Gestión de apartamentos"), html);
        assertTrue(!html.contains("Ã") && !html.contains("Â"), "Mojibake: se está leyendo UTF-8 como ISO-8859-1");
    }

    @Test
    void listaLosMinutosDeServicioPorApartamento() throws Exception {
        String html = get("/estadisticas").body();
        assertEquals(2, html.split("<tr class=\"minutos\"", -1).length - 1, html);
        assertTrue(html.contains("<td class=\"num\">110</td>"), "Casa del Río: 90 + 20 min: " + html);
    }
}
