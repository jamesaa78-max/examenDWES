package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.NoEncontradoException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Controlador (UT5): cierra un apartamento (cancela todas sus reservas confirmadas). */
@WebServlet("/apartamentos/cerrar")
public class CerrarApartamentoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** POST con el parámetro {@code apartamento}: no es un número, 400; no existe, 404; bien, redirige a la lista. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = peticion.getParameter("apartamento");
        if (!Validacion.esVacio(texto) && Validacion.esLargo(texto)) {
            ApartamentoService servicio = (ApartamentoService) getServletContext().getAttribute("apartamentoService");
            try {
                servicio.cerrar(Long.parseLong(texto.trim()));
                respuesta.sendRedirect(peticion.getContextPath() + "/apartamentos?ok=cerrado");
            } catch (NoEncontradoException e) {
                respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            }
        } else {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Apartamento no válido: " + texto);
        }
    }
}
