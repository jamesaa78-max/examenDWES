package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import es.dwes.apartamentos.servicio.TrabajadorService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** Controlador (UT5): lista los trabajadores (GET) y borra uno (POST). */
@WebServlet("/trabajadores")
public class TrabajadoresServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TrabajadorService servicio() {
        return (TrabajadorService) getServletContext().getAttribute("trabajadorService");
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        mostrar(peticion, respuesta, HttpServletResponse.SC_OK);
    }

    /** POST con el parámetro {@code id}: no es un número, 400; no existe, 404; tiene servicios, 400 con el motivo. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("id");
        if (Validacion.esVacio(texto) || !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Trabajador no válido: " + texto);
            return;
        }
        try {
            servicio().borrar(Long.parseLong(texto.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/trabajadores?ok=borrado");
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ReglaDeNegocioException e) {
            peticion.setAttribute("errores", Map.of("general", e.getMessage()));
            mostrar(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, int estado)
            throws ServletException, IOException {
        peticion.setAttribute("trabajadores", servicio().listar());
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/trabajadores.jsp").forward(peticion, respuesta);
    }
}
