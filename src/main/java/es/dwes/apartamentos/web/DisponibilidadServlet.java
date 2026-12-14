package es.dwes.apartamentos.web;

import static es.dwes.apartamentos.web.Validacion.esEntero;
import static es.dwes.apartamentos.web.Validacion.esFecha;
import static es.dwes.apartamentos.web.Validacion.esVacio;

import es.dwes.apartamentos.servicio.DisponibleDto;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import es.dwes.apartamentos.servicio.ReservaDto;
import es.dwes.apartamentos.servicio.ReservaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/disponibilidad")
public class DisponibilidadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTA = "/WEB-INF/vistas/disponibilidad.jsp";

    private ReservaService reservas() {
        return (ReservaService) getServletContext().getAttribute("reservaService");
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String entrada = peticion.getParameter("entrada");
        String salida = peticion.getParameter("salida");
        String huespedes = peticion.getParameter("huespedes");

        if (entrada == null && salida == null && huespedes == null) {
            mostrar(peticion, respuesta, HttpServletResponse.SC_OK);
            return;
        }

        Map<String, String> errores = validar(entrada, salida, huespedes);
        if (!errores.isEmpty()) {
            peticion.setAttribute("errores", errores);
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            List<DisponibleDto> disponibles = reservas().disponibles(
                    LocalDate.parse(entrada.trim()),
                    LocalDate.parse(salida.trim()),
                    Integer.parseInt(huespedes.trim()));
            peticion.setAttribute("disponibles", disponibles);
            mostrar(peticion, respuesta, HttpServletResponse.SC_OK);
        } catch (ReglaDeNegocioException e) {
            peticion.setAttribute("errores", Map.of("general", e.getMessage()));
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setCharacterEncoding("UTF-8");
        String entrada = peticion.getParameter("entrada");
        String salida = peticion.getParameter("salida");
        String huespedes = peticion.getParameter("huespedes");

        Map<String, String> errores = validar(entrada, salida, huespedes);
        if (!errores.isEmpty()) {
            peticion.setAttribute("errores", errores);
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            ReservaDto reserva = reservas().reservarElMasBarato(
                    LocalDate.parse(entrada.trim()),
                    LocalDate.parse(salida.trim()),
                    Integer.parseInt(huespedes.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/reservas?apartamento=" + reserva.apartamentoId());
        } catch (ReglaDeNegocioException e) {
            peticion.setAttribute("errores", Map.of("general", e.getMessage()));
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    /** Las mismas comprobaciones de forma que ValidadorReserva para entrada, salida y huéspedes. */
    private Map<String, String> validar(String entrada, String salida, String huespedes) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (esVacio(entrada)) {
            errores.put("entrada", "La entrada es obligatoria.");
        } else if (!esFecha(entrada)) {
            errores.put("entrada", "La entrada no es válida (AAAA-MM-DD).");
        }
        if (esVacio(salida)) {
            errores.put("salida", "La salida es obligatoria.");
        } else if (!esFecha(salida)) {
            errores.put("salida", "La salida no es válida (AAAA-MM-DD).");
        }
        if (esVacio(huespedes)) {
            errores.put("huespedes", "El número de huéspedes es obligatorio.");
        } else if (!esEntero(huespedes)) {
            errores.put("huespedes", "Los huéspedes deben ser un número.");
        }
        return errores;
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, int estado)
            throws ServletException, IOException {
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher(VISTA).forward(peticion, respuesta);
    }
}
