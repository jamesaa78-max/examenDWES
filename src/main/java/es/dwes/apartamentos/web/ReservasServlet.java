package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import es.dwes.apartamentos.servicio.ReservaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** Controlador (UT5): lista las reservas (todas o las de un apartamento) y borra una cancelada (POST). */
@WebServlet("/reservas")
public class ReservasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ReservaService reservas() {
        return (ReservaService) getServletContext().getAttribute("reservaService");
    }

    private ApartamentoService apartamentos() {
        return (ApartamentoService) getServletContext().getAttribute("apartamentoService");
    }

    /** GET /reservas[?apartamento=ID]. Sin id, todas; id no numérico, 400; id que no existe, 404. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("apartamento");
        if (!Validacion.esVacio(texto) && !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Apartamento no válido: " + texto);
            return;
        }
        try {
            mostrar(peticion, respuesta, texto, HttpServletResponse.SC_OK);
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    /** POST con el parámetro {@code id}: no es un número, 400; no existe, 404; sigue confirmada, 400 con el motivo. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("id");
        if (Validacion.esVacio(texto) || !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Reserva no válida: " + texto);
            return;
        }
        try {
            reservas().borrar(Long.parseLong(texto.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/reservas?ok=borrado");
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ReglaDeNegocioException e) {
            peticion.setAttribute("errores", Map.of("general", e.getMessage()));
            mostrar(peticion, respuesta, null, HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    /** Carga los datos y se los pasa a la vista: lo usan doGet y doPost. */
    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, String apartamento, int estado)
            throws ServletException, IOException {
        peticion.setAttribute("apartamentos", apartamentos().listar(null));
        if (Validacion.esVacio(apartamento)) {
            peticion.setAttribute("reservas", reservas().todas());
        } else {
            long id = Long.parseLong(apartamento.trim());
            peticion.setAttribute("apartamento", apartamentos().buscar(id));
            peticion.setAttribute("reservas", reservas().delApartamento(id));
            peticion.setAttribute("ingresos", reservas().ingresosDelApartamento(id));
        }
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/reservas.jsp").forward(peticion, respuesta);
    }
}
