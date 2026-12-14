package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** Controlador (UT5): lista los apartamentos (GET) y borra uno (POST). */
@WebServlet("/apartamentos")
public class ApartamentosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ApartamentoService servicio() {
        return (ApartamentoService) getServletContext().getAttribute("apartamentoService");
    }

    /** GET /apartamentos?ciudad=Llanes (sin «ciudad» o en blanco, todos). */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        mostrar(peticion, respuesta, HttpServletResponse.SC_OK);
    }

    /** POST con el parámetro {@code id}: no es un número, 400; no existe, 404; tiene reservas o servicios, 400 con el motivo. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("id");
        if (Validacion.esVacio(texto) || !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Apartamento no válido: " + texto);
            return;
        }
        try {
            servicio().borrar(Long.parseLong(texto.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/apartamentos?ok=borrado");
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ReglaDeNegocioException e) {
            peticion.setAttribute("errores", Map.of("general", e.getMessage()));
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, int estado)
            throws ServletException, IOException {
        String ciudad = peticion.getParameter("ciudad");
        peticion.setAttribute("ciudad", ciudad == null ? "" : ciudad.trim());
        peticion.setAttribute("apartamentos", servicio().listar(ciudad));
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/apartamentos.jsp").forward(peticion, respuesta);
    }
}
