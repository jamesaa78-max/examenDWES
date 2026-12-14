package es.dwes.apartamentos.web;

import es.dwes.apartamentos.servicio.ApartamentoService;
import es.dwes.apartamentos.servicio.NoEncontradoException;
import es.dwes.apartamentos.servicio.ReglaDeNegocioException;
import es.dwes.apartamentos.servicio.ServicioService;
import es.dwes.apartamentos.servicio.TrabajadorService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Controlador (UT5): edita un servicio ya registrado (el alta se hace en /servicios, desde el trabajador). */
@WebServlet("/servicios/editar")
public class ServicioEditarServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ServicioService servicios() {
        return (ServicioService) getServletContext().getAttribute("servicioService");
    }

    /** GET /servicios/editar?id=ID. Sin id o no numérico, 400; no existe, 404. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String id = peticion.getParameter("id");
        if (Validacion.esVacio(id) || !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Servicio no válido: " + id);
            return;
        }
        try {
            mostrar(peticion, respuesta, Long.parseLong(id.trim()), HttpServletResponse.SC_OK);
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
        String trabajador = peticion.getParameter("trabajador");
        String apartamento = peticion.getParameter("apartamento");
        String nombreServicio = peticion.getParameter("nombreServicio");
        String minutos = peticion.getParameter("minutos");
        if (Validacion.esVacio(id) || !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Servicio no válido: " + id);
            return;
        }
        long idServicio = Long.parseLong(id.trim());
        Map<String, String> errores = ValidadorServicio.validar(trabajador, apartamento, nombreServicio, minutos);
        try {
            if (errores.isEmpty()) {
                try {
                    servicios().actualizar(idServicio, Long.parseLong(trabajador.trim()),
                            Long.parseLong(apartamento.trim()), nombreServicio, Integer.parseInt(minutos.trim()));
                    respuesta.sendRedirect(peticion.getContextPath() + "/servicios/todos?ok=guardado");
                    return;
                } catch (NoEncontradoException e) {
                    throw e;
                } catch (ReglaDeNegocioException e) {
                    errores = new LinkedHashMap<>();
                    errores.put("general", e.getMessage());
                }
            }
            peticion.setAttribute("errores", errores);
            mostrar(peticion, respuesta, idServicio, HttpServletResponse.SC_BAD_REQUEST);
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void mostrar(HttpServletRequest peticion, HttpServletResponse respuesta, long id, int estado)
            throws ServletException, IOException {
        peticion.setAttribute("item", servicios().buscar(id));
        peticion.setAttribute("trabajadores",
                ((TrabajadorService) getServletContext().getAttribute("trabajadorService")).listar());
        peticion.setAttribute("apartamentos",
                ((ApartamentoService) getServletContext().getAttribute("apartamentoService")).listar(null));
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/servicio-form.jsp").forward(peticion, respuesta);
    }
}
