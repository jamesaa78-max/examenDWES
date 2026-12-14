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
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Controlador (UT5): el formulario de apartamentos, para crear (sin {@code id}) y para editar (con {@code id}). */
@WebServlet("/apartamentos/form")
public class ApartamentoFormServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ApartamentoService servicio() {
        return (ApartamentoService) getServletContext().getAttribute("apartamentoService");
    }

    /** GET /apartamentos/form (nuevo) o /apartamentos/form?id=ID (editar). Id no numérico, 400; no existe, 404. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String id = peticion.getParameter("id");
        if (!Validacion.esVacio(id) && !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Apartamento no válido: " + id);
            return;
        }
        try {
            mostrar(peticion, respuesta, id, HttpServletResponse.SC_OK);
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    /** POST: valida la forma (400), aplica las reglas (400) y, si todo va bien, redirige a la lista. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setCharacterEncoding("UTF-8");
        String id = peticion.getParameter("id");
        String nombre = peticion.getParameter("nombre");
        String ciudad = peticion.getParameter("ciudad");
        String plazas = peticion.getParameter("plazas");
        String precio = peticion.getParameter("precioNoche");
        boolean petFriendly = peticion.getParameter("petFriendly") != null;
        if (!Validacion.esVacio(id) && !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Apartamento no válido: " + id);
            return;
        }
        try {
            Map<String, String> errores = ValidadorApartamento.validar(nombre, ciudad, plazas, precio);
            if (errores.isEmpty()) {
                try {
                    if (Validacion.esVacio(id)) {
                        servicio().crear(nombre, ciudad, Integer.parseInt(plazas.trim()),
                                new BigDecimal(precio.trim()), petFriendly);
                    } else {
                        servicio().actualizar(Long.parseLong(id.trim()), nombre, ciudad,
                                Integer.parseInt(plazas.trim()), new BigDecimal(precio.trim()), petFriendly);
                    }
                    respuesta.sendRedirect(peticion.getContextPath() + "/apartamentos?ok=guardado");
                    return;
                } catch (NoEncontradoException e) {
                    throw e;
                } catch (ReglaDeNegocioException e) {
                    errores = new LinkedHashMap<>();
                    errores.put("general", e.getMessage());
                }
            }
            peticion.setAttribute("errores", errores);
            mostrar(peticion, respuesta, id, HttpServletResponse.SC_BAD_REQUEST);
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, String id, int estado)
            throws ServletException, IOException {
        if (!Validacion.esVacio(id)) {
            peticion.setAttribute("item", servicio().buscar(Long.parseLong(id.trim())));
        }
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/apartamento-form.jsp").forward(peticion, respuesta);
    }
}
