package es.dwes.apartamentos.examen;

import es.dwes.apartamentos.dao.DaoFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Carga los datos de cada apartado del examen. YA ESTÁ HECHO: no se modifica y no forma parte de lo que se pide.
 *
 * <p>Cada guion de datos es código Java (una clase que hereda de {@link Guion} y usa los DAO del proyecto). Llegan
 * compilados y cifrados con AES-256 ({@code datos-examen/paso-a.dat}, {@code paso-b.dat}, {@code paso-c.dat}); la
 * clave de cada uno no está en el proyecto: la dice el profesor cuando toca cargarlo.
 */
public final class CargadorExamen {

    /** La base de datos de la que leen los tests del examen: un fichero de H2 en {@code datos/} (Git lo ignora). */
    public static final String URL_EXAMEN = "jdbc:h2:file:./datos/examen";
    private static final List<String> PASOS = List.of("a", "b", "c");

    private CargadorExamen() { }

    /**
     * La clave de un apartado que viene con el examen ("" si no viene). */
    static String claveGuardada(String paso) {
        try (java.io.InputStream entrada = CargadorExamen.class.getResourceAsStream("/datos-examen/indice.dat")) {
            java.util.Properties claves = new java.util.Properties();
            if (entrada != null) {
                claves.load(entrada);
            }
            return claves.getProperty(paso, "");
        } catch (java.io.IOException e) {
            return "";
        }
    }

    /**
     * Carga el guion de un apartado en la base de datos de esa URL.
     * El A empieza de cero (se puede repetir para volver al principio); el B necesita el A y el C necesita el B.
     *
     * @return una frase que cuenta lo que ha pasado
     * @throws IllegalArgumentException si la clave no es la de ese apartado o falta cargar el anterior
     */
    public static String cargar(String url, String paso, String clave) {
        // Sin clave escrita, se usa la que viene con el examen.
        if (paso == null || !PASOS.contains(paso)) {
            throw new IllegalArgumentException("Apartado desconocido: " + paso);
        }
        byte[] guion = descifrar(paso, clave == null || clave.isBlank() ? claveGuardada(paso) : clave);
        try (DaoFactory fabrica = DaoFactory.crear("jdbc", url);      // crea las tablas si no existen
                Connection con = DriverManager.getConnection(url, "sa", "")) {
            List<String> ya = cargados(con);
            if (ya.contains(paso) && !paso.equals("a")) {
                return "Los datos del apartado " + paso.toUpperCase() + " ya estaban cargados.";
            }
            int i = PASOS.indexOf(paso);
            if (i > 0 && !ya.contains(PASOS.get(i - 1))) {
                throw new IllegalArgumentException("Antes hay que cargar los datos del apartado "
                        + PASOS.get(i - 1).toUpperCase() + ".");
            }
            try (Statement st = con.createStatement()) {
                if (paso.equals("a")) {
                    st.execute("delete from paso_cargado");
                }
                ejecutar(guion, fabrica);
                st.execute("insert into paso_cargado (paso) values ('" + paso + "')");
            }
            return "Datos del apartado " + paso.toUpperCase() + " cargados.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron cargar los datos: " + e.getMessage(), e);
        }
    }

    /** Carga un guion compilado y sin cifrar (lo usa el profesor al corregir). Solo una vez. */
    public static String cargarExtra(String url, byte[] guion) {
        try (DaoFactory fabrica = DaoFactory.crear("jdbc", url);
                Connection con = DriverManager.getConnection(url, "sa", "")) {
            if (cargados(con).contains("extra")) {
                return "El guion extra ya estaba cargado.";
            }
            ejecutar(guion, fabrica);
            try (Statement st = con.createStatement()) {
                st.execute("insert into paso_cargado (paso) values ('extra')");
            }
            return "Guion extra cargado.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cargar el guion extra: " + e.getMessage(), e);
        }
    }

    /** Convierte los bytes de una clase compilada en un {@link Guion} y lo ejecuta con esos DAO. */
    private static void ejecutar(byte[] clase, DaoFactory fabrica) {
        ClassLoader cargador = new ClassLoader(CargadorExamen.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String nombre) {
                return defineClass(null, clase, 0, clase.length);
            }
        };
        try {
            Guion guion = (Guion) cargador.loadClass("guion.DelExamen").getDeclaredConstructor().newInstance();
            guion.ejecutar(fabrica);
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("El guion de datos no se pudo ejecutar: " + e, e);
        }
    }

    /** Qué apartados tienen ya sus datos en esa base de datos (lista vacía si no existe o no se puede abrir). */
    public static List<String> cargados(String url) {
        try (Connection con = DriverManager.getConnection(url, "sa", "")) {
            return cargados(con);
        } catch (SQLException e) {
            return List.of();
        }
    }

    private static List<String> cargados(Connection con) throws SQLException {
        List<String> pasos = new ArrayList<>();
        try (Statement st = con.createStatement()) {
            st.execute("create table if not exists paso_cargado (paso varchar(20) primary key)");
            try (ResultSet rs = st.executeQuery("select paso from paso_cargado order by paso")) {
                while (rs.next()) {
                    pasos.add(rs.getString(1));
                }
            }
        }
        return pasos;
    }

    // --- Cifrado -------------------------------------------------------------------------------------------------

    private static byte[] descifrar(String paso, String clave) {
        try (InputStream in = CargadorExamen.class.getResourceAsStream("/datos-examen/paso-" + paso + ".dat")) {
            if (in == null) {
                throw new IllegalStateException("Falta src/main/resources/datos-examen/paso-" + paso + ".dat");
            }
            return cifrador(Cipher.DECRYPT_MODE, paso, clave).doFinal(in.readAllBytes());
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("Esa no es la clave del apartado " + paso.toUpperCase() + ".");
        } catch (java.io.IOException e) {
            throw new IllegalStateException("No se pudo leer el guion del apartado " + paso.toUpperCase(), e);
        }
    }

    /** Lo usa el profesor para preparar los ficheros {@code .dat}. */
    public static byte[] cifrar(String paso, String clave, byte[] guion) throws GeneralSecurityException {
        return cifrador(Cipher.ENCRYPT_MODE, paso, clave).doFinal(guion);
    }

    private static Cipher cifrador(int modo, String paso, String clave) throws GeneralSecurityException {
        String limpia = clave == null ? "" : clave.strip().toLowerCase();
        byte[] sal = MessageDigest.getInstance("SHA-256").digest(("dwes-examen-" + paso).getBytes(StandardCharsets.UTF_8));
        byte[] llave = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(limpia.toCharArray(), sal, 200_000, 256)).getEncoded();
        Cipher cifrador = Cipher.getInstance("AES/GCM/NoPadding");
        cifrador.init(modo, new SecretKeySpec(llave, "AES"), new GCMParameterSpec(128, Arrays.copyOf(sal, 12)));
        return cifrador;
    }
}
