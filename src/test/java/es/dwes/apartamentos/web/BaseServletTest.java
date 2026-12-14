package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.ReservaService;
import es.dwes.apartamentos.servicio.ServicioService;
import es.dwes.apartamentos.servicio.TrabajadorService;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.loader.WebappLoader;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

/**
 * Arranca un Tomcat de verdad en un puerto libre, con tus servlets, y le hace peticiones HTTP.
 * YA ESTÁ HECHO: no hace falta que lo entiendas hoy.
 */
abstract class BaseServletTest {

    private static final Logger REGISTRO = Logger.getLogger("org.apache");

    /** El contexto de la aplicación: las rutas de los tests se escriben sin él. */
    static final String CONTEXTO = "/apartamentos";

    @TempDir
    Path temporal;

    private Tomcat tomcat;
    private Context contexto;
    private final HttpClient cliente = HttpClient.newHttpClient();

    @BeforeEach
    void arrancar() throws Exception {
        // Cada test, con su propia base de datos en memoria y el modo de acceso a datos que toque.
        System.setProperty("apartamentos.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        System.setProperty("apartamentos.dao", modo());
        REGISTRO.setLevel(Level.OFF);
        tomcat = new Tomcat();
        tomcat.setBaseDir(temporal.toString());
        tomcat.setPort(0);
        tomcat.getConnector();

        // Mismo contexto que en el servidor de verdad: así se nota si una redirección se olvida de él.
        contexto = tomcat.addContext(CONTEXTO, new File("src/main/webapp").getAbsolutePath());
        // Busca las anotaciones @WebServlet en tus clases ya compiladas.
        contexto.addLifecycleListener(new org.apache.catalina.startup.ContextConfig());
        // Rapidez: de las bibliotecas solo se examina la de JSTL (las demás no traen etiquetas ni servlets).
        org.apache.tomcat.util.scan.StandardJarScanFilter filtro = new org.apache.tomcat.util.scan.StandardJarScanFilter();
        filtro.setDefaultPluggabilityScan(false);
        filtro.setDefaultTldScan(false);
        filtro.setTldScan("*jstl*.jar");
        contexto.getJarScanner().setJarScanFilter(filtro);
        WebResourceRoot recursos = new StandardRoot(contexto);
        recursos.addPreResources(new DirResourceSet(recursos, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        contexto.setResources(recursos);
        // Para las páginas JSP: el motor Jasper y el servlet que atiende *.jsp.
        contexto.addServletContainerInitializer(new org.apache.jasper.servlet.JasperInitializer(), null);
        // Rapidez: las JSP ya compiladas se guardan en target/ y se reutilizan de un test a otro.
        File jspCompiladas = new File("target/jsp-tests");
        jspCompiladas.mkdirs();
        Tomcat.addServlet(contexto, "jsp", new org.apache.jasper.servlet.JspServlet())
                .addInitParameter("scratchdir", jspCompiladas.getAbsolutePath());
        contexto.addServletMappingDecoded("*.jsp", "jsp");
        // Tests y servidor comparten las mismas clases: así el test puede preparar los datos.
        WebappLoader cargador = new WebappLoader();
        cargador.setDelegate(true);
        contexto.setLoader(cargador);
        tomcat.start();
    }

    @AfterEach
    void parar() throws Exception {
        tomcat.stop();
        tomcat.destroy();
        System.clearProperty("apartamentos.url");
        System.clearProperty("apartamentos.dao");
    }

    /** Modo de acceso a datos con el que se prueba la web: "jpa", "jdbc" o "memoria". */
    String modo() {
        return "jpa";
    }

    /** Los mismos servicios que usa el servidor, para preparar y comprobar datos. */
    ApartamentoService apartamentos() {
        return (ApartamentoService) contexto.getServletContext().getAttribute("apartamentoService");
    }

    ReservaService reservas() {
        return (ReservaService) contexto.getServletContext().getAttribute("reservaService");
    }

    TrabajadorService trabajadores() {
        return (TrabajadorService) contexto.getServletContext().getAttribute("trabajadorService");
    }

    ServicioService servicios() {
        return (ServicioService) contexto.getServletContext().getAttribute("servicioService");
    }

    HttpResponse<String> get(String ruta) throws Exception {
        return enviar(peticion(ruta).GET().build());
    }

    /** Envía un formulario como lo haría el navegador. Recibe pares nombre, valor. */
    HttpResponse<String> enviarFormulario(String ruta, String... pares) throws Exception {
        StringBuilder cuerpo = new StringBuilder();
        for (int i = 0; i < pares.length; i += 2) {
            cuerpo.append(i == 0 ? "" : "&")
                    .append(pares[i]).append('=')
                    .append(URLEncoder.encode(pares[i + 1], StandardCharsets.UTF_8));
        }
        return enviar(peticion(ruta)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString()))
                .build());
    }

    private HttpRequest.Builder peticion(String ruta) {
        int puerto = tomcat.getConnector().getLocalPort();
        return HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + CONTEXTO + ruta));
    }

    private HttpResponse<String> enviar(HttpRequest peticion) throws Exception {
        return cliente.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    static String tipo(HttpResponse<String> respuesta) {
        return respuesta.headers().firstValue("Content-Type").orElse("")
                .toLowerCase().replace(" ", "");
    }
}
