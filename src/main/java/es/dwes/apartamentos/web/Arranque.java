package es.dwes.apartamentos.web;

import es.dwes.apartamentos.dao.DaoFactory;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.Reserva;
import es.dwes.apartamentos.modelo.Servicio;
import es.dwes.apartamentos.modelo.Trabajador;
import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.EstadisticasService;
import es.dwes.apartamentos.servicio.ReservaService;
import es.dwes.apartamentos.servicio.ServicioService;
import es.dwes.apartamentos.servicio.TrabajadorService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Se ejecuta al arrancar y al parar la aplicación: elige el modo de acceso a datos, crea unos datos de
 * prueba (inventados) si la base de datos está vacía y deja los servicios en el ámbito "application".
 */
@WebListener
public class Arranque implements ServletContextListener {

    private DaoFactory fabrica;

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext aplicacion = evento.getServletContext();
        // Los valores salen de web.xml; los tests los cambian con -Dapartamentos.dao y -Dapartamentos.url.
        String modo = System.getProperty("apartamentos.dao", aplicacion.getInitParameter("dao.modo"));
        String url = System.getProperty("apartamentos.url", aplicacion.getInitParameter("jdbc.url"));
        fabrica = DaoFactory.crear(modo, url);
        if (fabrica.apartamentoDao().todos().isEmpty()) {
            datosDePrueba();
        }
        aplicacion.setAttribute("apartamentoService",
                new ApartamentoService(fabrica.apartamentoDao(), fabrica.reservaDao(), fabrica.servicioDao()));
        aplicacion.setAttribute("reservaService",
                new ReservaService(fabrica.apartamentoDao(), fabrica.reservaDao()));
        aplicacion.setAttribute("trabajadorService", new TrabajadorService(fabrica.trabajadorDao(), fabrica.servicioDao()));
        aplicacion.setAttribute("estadisticasService",
                new EstadisticasService(fabrica.apartamentoDao(), fabrica.reservaDao(), fabrica.servicioDao()));
        aplicacion.setAttribute("servicioService", new ServicioService(fabrica.trabajadorDao(),
                fabrica.apartamentoDao(), fabrica.servicioDao()));
    }

    /** Todo inventado: ni los nombres, ni los DNI, ni los IBAN corresponden a nadie. */
    private void datosDePrueba() {
        Apartamento casaRio = fabrica.apartamentoDao().guardar(
                new Apartamento("Casa del Río", "Cangas de Onís", 4, new BigDecimal("90.00"), true));
        Apartamento cabana = fabrica.apartamentoDao().guardar(
                new Apartamento("Cabaña del Pico", "Llanes", 6, new BigDecimal("120.00"), false));
        fabrica.apartamentoDao().guardar(
                new Apartamento("Hórreo de la Villa", "Llanes", 2, new BigDecimal("75.00"), true));
        Trabajador marta = fabrica.trabajadorDao().guardar(new Trabajador("Marta", "Alonso Pérez", "11111111H",
                "Calle Inventada 1, Gijón", "ES0000000000000000000001", new BigDecimal("12.00")));
        Trabajador luis = fabrica.trabajadorDao().guardar(new Trabajador("Luis", "Blanco Gil", "22222222J",
                "Calle Inventada 2, Oviedo", "ES0000000000000000000002", new BigDecimal("15.00")));
        LocalDate hoy = LocalDate.now();
        fabrica.reservaDao().guardar(new Reserva(casaRio, hoy.plusDays(5), hoy.plusDays(8), 3));
        fabrica.reservaDao().guardar(new Reserva(cabana, hoy.plusDays(10), hoy.plusDays(12), 5));
        fabrica.servicioDao().guardar(new Servicio(marta, casaRio, "Limpieza", 90));
        fabrica.servicioDao().guardar(new Servicio(marta, cabana, "Lavandería", 45));
        fabrica.servicioDao().guardar(new Servicio(luis, casaRio, "Entrega de llaves", 20));
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        if (fabrica != null) {
            fabrica.close();
        }
    }
}
