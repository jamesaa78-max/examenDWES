package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ServicioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Controlador (UT5): lista todos los servicios (GET) y borra uno (POST). */
@WebServlet("/servicios/todos")
public class ServiciosTodosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ServicioService servicio() {
        return (ServicioService) getServletContext().getAttribute("servicioService");
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("servicios", servicio().listar());
        peticion.getRequestDispatcher("/WEB-INF/vistas/servicios-todos.jsp").forward(peticion, respuesta);
    }

    /** POST con el parámetro {@code id}: no es un número, 400; no existe, 404; bien, redirige a la lista. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("id");
        if (Validacion.esVacio(texto) || !Validacion.esLargo(texto)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Servicio no válido: " + texto);
            return;
        }
        try {
            servicio().borrar(Long.parseLong(texto.trim()));
            respuesta.sendRedirect(peticion.getContextPath() + "/servicios/todos?ok=borrado");
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
