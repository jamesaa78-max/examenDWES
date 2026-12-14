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
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador (UT5): el formulario de reservas, para crear (sin {@code id}) y para editar (con {@code id}).
 * Al crear se elige el apartamento; al editar, el apartamento no cambia.
 */
@WebServlet("/reservas/form")
public class ReservaFormServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ReservaService reservas() {
        return (ReservaService) getServletContext().getAttribute("reservaService");
    }

    private ApartamentoService apartamentos() {
        return (ApartamentoService) getServletContext().getAttribute("apartamentoService");
    }

    /**
     * GET /reservas/form[?apartamento=ID] (nueva, con ese apartamento preseleccionado) o /reservas/form?id=ID (editar).
     * Un id no numérico, 400; que no existe, 404.
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String id = peticion.getParameter("id");
        String apartamento = peticion.getParameter("apartamento");
        if ((!Validacion.esVacio(id) && !Validacion.esLargo(id))
                || (!Validacion.esVacio(apartamento) && !Validacion.esLargo(apartamento))) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parámetro no válido");
            return;
        }
        try {
            mostrar(peticion, respuesta, id, HttpServletResponse.SC_OK);
        } catch (NoEncontradoException e) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    /** POST: valida la forma (400), aplica las reglas (400) y, si todo va bien, redirige a las reservas del apartamento. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setCharacterEncoding("UTF-8");
        String id = peticion.getParameter("id");
        String apartamento = peticion.getParameter("apartamento");
        String entrada = peticion.getParameter("entrada");
        String salida = peticion.getParameter("salida");
        String huespedes = peticion.getParameter("huespedes");
        if (!Validacion.esVacio(id) && !Validacion.esLargo(id)) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Reserva no válida: " + id);
            return;
        }
        Map<String, String> errores = ValidadorReserva.validar(apartamento, entrada, salida, huespedes);
        try {
            if (errores.isEmpty()) {
                try {
                    LocalDate desde = LocalDate.parse(entrada.trim());
                    LocalDate hasta = LocalDate.parse(salida.trim());
                    int personas = Integer.parseInt(huespedes.trim());
                    long idApartamento = Long.parseLong(apartamento.trim());
                    if (Validacion.esVacio(id)) {
                        reservas().reservar(idApartamento, desde, hasta, personas);
                    } else {
                        reservas().actualizar(Long.parseLong(id.trim()), desde, hasta, personas);
                    }
                    respuesta.sendRedirect(peticion.getContextPath() + "/reservas?apartamento=" + idApartamento
                            + "&ok=guardado");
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
            peticion.setAttribute("item", reservas().buscar(Long.parseLong(id.trim())));
        }
        peticion.setAttribute("apartamentos", apartamentos().listar(null));
        respuesta.setStatus(estado);
        peticion.getRequestDispatcher("/WEB-INF/vistas/reserva-form.jsp").forward(peticion, respuesta);
    }
}
