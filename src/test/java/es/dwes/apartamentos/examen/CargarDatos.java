package es.dwes.apartamentos.examen;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Carga los datos de un apartado sin arrancar la aplicación. YA ESTÁ HECHO: no se modifica.
 *
 * <pre>
 *   ./mvnw -o test -Pdatos "-Dexamen.paso=a"
 * </pre>
 *
 * No es un test: con una pasada normal de tests no se ejecuta.
 */
class CargarDatos {

    @Test
    void cargar() throws Exception {
        String pasos = System.getProperty("examen.paso");
        Assumptions.assumeTrue(pasos != null && !pasos.isBlank(), "Se lanza con -Pdatos y -Dexamen.paso");
        String[] paso = pasos.strip().toLowerCase().split(",");
        String[] clave = System.getProperty("examen.clave", "").split(",");
        StringBuilder resumen = new StringBuilder();
        for (int i = 0; i < paso.length; i++) {
            resumen.append("  ").append(CargadorExamen.cargar(CargadorExamen.URL_EXAMEN, paso[i].strip(),
                    i < clave.length ? clave[i] : "")).append('\n');
        }
        String extra = System.getProperty("examen.extra");
        if (extra != null && !extra.isBlank()) {
            resumen.append("  ").append(CargadorExamen.cargarExtra(CargadorExamen.URL_EXAMEN,
                    Files.readAllBytes(Path.of(extra)))).append('\n');
        }
        System.out.println("\n=========== DATOS DEL EXAMEN ===========\n" + resumen
                + "========================================\n");
    }
}
