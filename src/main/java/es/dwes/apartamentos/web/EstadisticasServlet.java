package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.EstadisticasService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** Controlador (UT5): la pantalla de estadísticas con los tres indicadores (KPI). */
@WebServlet("/estadisticas")
public class EstadisticasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        EstadisticasService servicio = (EstadisticasService) getServletContext().getAttribute("estadisticasService");
        peticion.setAttribute("estadisticas", servicio.calcular(LocalDate.now()));
        peticion.getRequestDispatcher("/WEB-INF/vistas/estadisticas.jsp").forward(peticion, respuesta);
    }
}
