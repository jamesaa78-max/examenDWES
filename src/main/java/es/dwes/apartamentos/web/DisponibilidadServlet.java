package es.dwes.apartamentos.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/disponibilidad")
public class DisponibilidadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        // TODO examen, C1: escribe aquí la búsqueda (lee el enunciado) y borra la línea de abajo.
        throw new UnsupportedOperationException();
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        // TODO examen, C2: escribe aquí la reserva (lee el enunciado) y borra la línea de abajo.
        throw new UnsupportedOperationException();
    }
}
