package es.dwes.apartamentos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/**
 * Enseña, al terminar {@code ./mvnw test}, los puntos de la parte práctica que ya llevas.
 *
 * <p>Se activa sola (ver {@code META-INF/services} y {@code junit-platform.properties}). Lee la tabla de
 * {@code nota-practica.txt}: cada apartado vale unos puntos y los gana si pasan <b>todos</b> sus tests.
 * Un apartado cuyos tests no se han ejecutado (perfil {@code -Pa}/{@code -Pb}, o todavía sin hacer) cuenta 0.
 *
 * <p>La nota es <b>orientativa</b>: la nota oficial la calcula el profesor con su propio script y su propia
 * copia de la tabla; cambiar este fichero no cambia tu nota. Lo que no puede comprobar un test
 * (tu test propio y el Javadoc) lo corrige el profesor a mano.
 */
public class NotaPractica implements BeforeAllCallback, TestWatcher {

    private static final ExtensionContext.Namespace NS = ExtensionContext.Namespace.create(NotaPractica.class);

    /** Una fila de la tabla: etiqueta | puntos | filtro (clase#metodo+metodo) o MANUAL | detalle. */
    private record Grupo(String etiqueta, BigDecimal puntos, boolean manual, String detalle, Pattern clase,
                         List<Pattern> metodos) {
        boolean contiene(String c, String m) {
            return !manual && clase.matcher(c).matches()
                    && (metodos.isEmpty() || metodos.stream().anyMatch(p -> p.matcher(m).matches()));
        }
    }

    private static final class Resumen implements ExtensionContext.Store.CloseableResource {
        private final List<Grupo> grupos;
        private final int[] ejecutados;
        private final int[] fallidos;
        private int fallosFueraDeLaTabla;

        Resumen(List<Grupo> grupos) {
            this.grupos = grupos;
            this.ejecutados = new int[grupos.size()];
            this.fallidos = new int[grupos.size()];
        }

        synchronized void anotar(String clase, String metodo, boolean ok) {
            boolean enTabla = false;
            for (int i = 0; i < grupos.size(); i++) {
                if (grupos.get(i).contiene(clase, metodo)) {
                    enTabla = true;
                    ejecutados[i]++;
                    if (!ok) {
                        fallidos[i]++;
                    }
                }
            }
            if (!enTabla && !ok) {
                fallosFueraDeLaTabla++;
            }
        }

        @Override
        public void close() {
            StringBuilder sb = new StringBuilder("\n");
            sb.append("=========== NOTA DE LA PRACTICA (automatica y orientativa) ===========\n");
            BigDecimal ganados = BigDecimal.ZERO;
            BigDecimal posibles = BigDecimal.ZERO;
            BigDecimal aMano = BigDecimal.ZERO;
            for (int i = 0; i < grupos.size(); i++) {
                Grupo g = grupos.get(i);
                if (g.manual()) {
                    aMano = aMano.add(g.puntos());
                    sb.append(String.format("  %-16s a mano   / %s   %s%n", g.etiqueta(), fmt(g.puntos()), g.detalle()));
                    continue;
                }
                posibles = posibles.add(g.puntos());
                String estado;
                if (ejecutados[i] == 0) {
                    estado = "-    sin ejecutar (apartado sin hacer, o perfil -Pa/-Pb)";
                } else if (fallidos[i] == 0) {
                    ganados = ganados.add(g.puntos());
                    estado = "OK";
                } else {
                    estado = "FALLA: " + fallidos[i] + " de " + ejecutados[i] + " tests";
                }
                String obtenidos = estado.startsWith("OK") ? fmt(g.puntos()) : "0,00";
                sb.append(String.format("  %-16s %s / %s   %s%n", g.etiqueta(), obtenidos, fmt(g.puntos()), estado));
            }
            sb.append("  ---------------------------------------------------------------------\n");
            sb.append(String.format("  Nota automatica: %s / %s   (+ hasta %s a mano: test propio y Javadoc)%n",
                    fmt(ganados), fmt(posibles), fmt(aMano)));
            if (fallosFueraDeLaTabla > 0) {
                sb.append("  ATENCION: ").append(fallosFueraDeLaTabla)
                        .append(" tests de la base fallan. No se debe romper nada que ya funcionaba.\n");
            }
            sb.append("  La nota oficial la calcula el profesor; esta tabla es solo para que sepas como vas.\n");
            sb.append("======================================================================\n");
            System.out.print(sb);
            try {
                Path destino = Path.of("target", "nota-practica.txt");
                Files.createDirectories(destino.getParent());
                Files.writeString(destino, sb.toString(), StandardCharsets.UTF_8);
            } catch (IOException ignorada) {
                // la tabla ya se ha enseñado por pantalla
            }
        }

        private static String fmt(BigDecimal n) {
            return n.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace('.', ',');
        }
    }

    // --- Extensión ---------------------------------------------------------------------------------------------

    @Override
    public void beforeAll(ExtensionContext contexto) {
        resumen(contexto);
    }

    @Override
    public void testSuccessful(ExtensionContext contexto) {
        anotar(contexto, true);
    }

    @Override
    public void testFailed(ExtensionContext contexto, Throwable causa) {
        anotar(contexto, false);
    }

    @Override
    public void testAborted(ExtensionContext contexto, Throwable causa) {
        anotar(contexto, false);
    }

    private void anotar(ExtensionContext contexto, boolean ok) {
        Resumen r = resumen(contexto);
        if (r != null) {
            r.anotar(contexto.getRequiredTestClass().getSimpleName(), contexto.getRequiredTestMethod().getName(), ok);
        }
    }

    private Resumen resumen(ExtensionContext contexto) {
        List<Grupo> grupos = TABLA.get();
        if (grupos.isEmpty()) {
            return null;
        }
        return contexto.getRoot().getStore(NS).getOrComputeIfAbsent(Resumen.class, k -> new Resumen(grupos), Resumen.class);
    }

    // --- Lectura de la tabla ----------------------------------------------------------------------------------

    private static final java.util.function.Supplier<List<Grupo>> TABLA = new java.util.function.Supplier<>() {
        private List<Grupo> cache;

        @Override
        public synchronized List<Grupo> get() {
            if (cache == null) {
                cache = leer();
            }
            return cache;
        }
    };

    private static List<Grupo> leer() {
        List<Grupo> grupos = new ArrayList<>();
        try (InputStream in = NotaPractica.class.getResourceAsStream("/nota-practica.txt")) {
            if (in == null) {
                return grupos;
            }
            BufferedReader lector = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String linea; (linea = lector.readLine()) != null; ) {
                linea = linea.strip();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] c = linea.split("\\|", 4);
                String filtro = c[2].strip();
                boolean manual = filtro.equals("MANUAL");
                Pattern clase = Pattern.compile(".*");
                List<Pattern> metodos = new ArrayList<>();
                if (!manual) {
                    String[] partes = filtro.split("#", 2);
                    clase = glob(partes[0]);
                    if (partes.length > 1) {
                        for (String m : partes[1].split("\\+")) {
                            metodos.add(glob(m));
                        }
                    }
                }
                grupos.add(new Grupo(c[0].strip(), new BigDecimal(c[1].strip()), manual,
                        c.length > 3 && manual ? c[3].strip() : "", clase, metodos));
            }
        } catch (IOException e) {
            return new ArrayList<>();
        }
        return grupos;
    }

    private static Pattern glob(String patron) {
        return Pattern.compile(Pattern.quote(patron.strip()).replace("*", "\\E.*\\Q"));
    }
}
