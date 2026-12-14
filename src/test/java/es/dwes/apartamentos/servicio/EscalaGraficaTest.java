package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class EscalaGraficaTest {

    private static List<String> eje(String maximo) {
        return EscalaGrafica.ejeY(new BigDecimal(maximo)).stream().map(BigDecimal::toPlainString).toList();
    }

    @Test
    void elEjeSeAjustaAlValorMayor() {
        assertEquals(List.of("0", "200", "400", "600"), eje("510.00"));
        assertEquals(List.of("0", "25", "50", "75", "100"), eje("100"));
        assertEquals(List.of("0", "2.5", "5", "7.5", "10"), eje("10"));
    }

    @Test
    void conValoresPequenosUsaDecimales() {
        assertEquals(List.of("0", "0.5", "1", "1.5", "2"), eje("2"));
    }

    @Test
    void sinDatosDibujaUnEjeVacioDeCeroACuatro() {
        assertEquals(List.of("0", "1", "2", "3", "4"), eje("0"));
    }
}
