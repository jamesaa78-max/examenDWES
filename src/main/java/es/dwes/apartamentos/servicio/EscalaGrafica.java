package es.dwes.apartamentos.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Calcula las marcas del eje vertical de una gráfica de barras para que se ajuste al valor mayor:
 * el paso es 1, 2, 2,5 o 5 por una potencia de 10 y el eje acaba en el primer múltiplo que cubre el máximo
 * (con unas 4 divisiones). Ejemplo: máximo 510 → 0, 200, 400, 600.
 */
public final class EscalaGrafica {

    private static final int DIVISIONES = 4;
    private static final double[] PASOS = {1, 2, 2.5, 5, 10};

    private EscalaGrafica() { }

    /** @return marcas de menor a mayor, empezando en 0; la última es el tope del eje (≥ maximo) */
    public static List<BigDecimal> ejeY(BigDecimal maximo) {
        BigDecimal paso = BigDecimal.ONE;
        if (maximo.signum() > 0) {
            double bruto = maximo.doubleValue() / DIVISIONES;
            int exponente = (int) Math.floor(Math.log10(bruto));
            for (double factor : PASOS) {
                paso = BigDecimal.valueOf(factor).scaleByPowerOfTen(exponente);
                if (paso.doubleValue() >= bruto) {
                    break;
                }
            }
        }
        int marcas = maximo.signum() > 0 ? maximo.divide(paso, 0, RoundingMode.CEILING).intValue() : DIVISIONES;
        List<BigDecimal> eje = new ArrayList<>();
        for (int i = 0; i <= marcas; i++) {
            BigDecimal marca = paso.multiply(BigDecimal.valueOf(i)).stripTrailingZeros();
            eje.add(marca.scale() < 0 ? marca.setScale(0) : marca); // 200, no 2E+2
        }
        return eje;
    }
}
