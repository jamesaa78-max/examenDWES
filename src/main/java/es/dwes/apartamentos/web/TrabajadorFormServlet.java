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
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador (UT5): el formulario de trabajadores, para crear (sin {@code id}) y para editar (con {@code id}).
 * El IBAN no llega nunca a la vista: al editar, dejarlo en blanco significa «no cambiarlo».
 */
@WebServlet("/trabajadores/form")
public class TrabajadorFormServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TrabajadorService servicio() {
        return (TrabajadorService) getServletContext().getAttribute("trabajadorService");
    }

    /** GET /trabajadores/form (nuevo) o ?id=ID (editar). Id no numérico, 400; no existe, 404. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String id = peticion.getParameter("id");
        if (!Validacion.esVacio(id) && !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Trabajador no válido: " + id);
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
        String apellidos = peticion.getParameter("apellidos");
        String dni = peticion.getParameter("dni");
        String direccion = peticion.getParameter("direccion");
        String iban = peticion.getParameter("iban");
        String precioHora = peticion.getParameter("precioHora");
        if (!Validacion.esVacio(id) && !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Trabajador no válido: " + id);
            return;
        }
        boolean nuevo = Validacion.esVacio(id);
        Map<String, String> errores = ValidadorTrabajador.validar(nombre, apellidos, dni, direccion, iban, precioHora, nuevo);
        try {
            if (errores.isEmpty()) {
                try {
                    if (nuevo) {
                        servicio().alta(nombre, apellidos, dni, direccion, iban, new BigDecimal(precioHora.trim()));
                    } else {
                        servicio().actualizar(Long.parseLong(id.trim()), nombre, apellidos, dni, direccion, iban,
                                new BigDecimal(precioHora.trim()));
                    }
                    respuesta.sendRedirect(peticion.getContextPath() + "/trabajadores?ok=guardado");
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
        peticion.getRequestDispatcher("/WEB-INF/vistas/trabajador-form.jsp").forward(peticion, respuesta);
    }
}
