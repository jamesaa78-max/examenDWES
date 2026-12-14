package es.dwes.apartamentos.web;

import es.dwes.apartamentos.examen.CargadorExamen;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * La página {@code /examen}: un botón por apartado que carga sus datos.
 * YA ESTÁ HECHO: no se modifica y no forma parte de lo que se pide.
 *
 * <p>Los datos se cargan en dos sitios a la vez: en la base de datos de la que leen los tests
 * ({@code datos/examen}) y en la de esta aplicación, para que veas lo mismo que comprueban los tests.
 */
@WebServlet("/examen")
public class ExamenServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("cargados", CargadorExamen.cargados(CargadorExamen.URL_EXAMEN));
        peticion.getRequestDispatcher("/WEB-INF/vistas/examen.jsp").forward(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String paso = peticion.getParameter("paso");
        String clave = peticion.getParameter("clave");
        try {
            String hecho = CargadorExamen.cargar(CargadorExamen.URL_EXAMEN, paso, clave);
            String modo = System.getProperty("apartamentos.dao", getServletContext().getInitParameter("dao.modo"));
            if (!"memoria".equals(modo)) {
                CargadorExamen.cargar(System.getProperty("apartamentos.url",
                        getServletContext().getInitParameter("jdbc.url")), paso, clave);
            }
            peticion.setAttribute("hecho", hecho);
        } catch (IllegalArgumentException | IllegalStateException e) {
            peticion.setAttribute("fallo", e.getMessage());
            respuesta.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
        doGet(peticion, respuesta);
    }
}
