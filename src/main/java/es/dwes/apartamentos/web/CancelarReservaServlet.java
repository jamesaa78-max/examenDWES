package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import es.dwes.apartamentos.servicio.ReservaDto;
import es.dwes.apartamentos.servicio.ReservaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Controlador (UT5): cancela una reserva. */
@WebServlet("/reservas/cancelar")
public class CancelarReservaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * POST con el parámetro {@code reserva}: no es un número, 400; no existe, 404; ya estaba cancelada, 400;
     * bien, redirige a las reservas de su apartamento.
     */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("reserva");
        if (Validacion.esVacio(texto) || !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Reserva no válida: " + texto);
            return;
        }
        ReservaService servicio = (ReservaService) getServletContext().getAttribute("reservaService");
        try {
            ReservaDto cancelada = servicio.cancelar(Long.parseLong(texto.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/reservas?apartamento=" + cancelada.apartamentoId()
                    + "&ok=cancelada");
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ReglaDeNegocioException e) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}
