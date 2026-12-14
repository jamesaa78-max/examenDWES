package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ServicioDao;
import es.dwes.apartamentos.dao.TrabajadorDao;
import es.dwes.apartamentos.modelo.Trabajador;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

/** Las reglas de los trabajadores (UT3). */
public class TrabajadorService {

    /** Ocho cifras y una letra. */
    private static final Pattern DNI = Pattern.compile("\\d{8}[A-Za-z]");

    private final TrabajadorDao trabajadores;
    private final ServicioDao servicios;

    public TrabajadorService(TrabajadorDao trabajadores, ServicioDao servicios) {
        this.trabajadores = trabajadores;
        this.servicios = servicios;
    }

    public List<TrabajadorDto> listar() {
        return trabajadores.todos().stream().map(Mapper::aDto).toList();
    }

    public TrabajadorDto buscar(long id) {
        return Mapper.aDto(trabajadores.buscar(id)
                .orElseThrow(() -> new NoEncontradoException("El trabajador no existe.")));
    }

    /**
     * Da de alta un trabajador.
     *
     * @throws ReglaDeNegocioException si falta algún dato, el DNI no tiene formato válido, el precio por hora
     *         no es positivo o ya hay un trabajador con ese DNI
     */
    public TrabajadorDto alta(String nombre, String apellidos, String dni, String direccion,
                              String ibanCuenta, BigDecimal precioHora) {
        if (esVacio(ibanCuenta)) {
            throw new ReglaDeNegocioException("Nombre, apellidos, dirección e IBAN son obligatorios.");
        }
        validar(null, nombre, apellidos, dni, direccion, precioHora);
        return Mapper.aDto(trabajadores.guardar(new Trabajador(nombre.trim(), apellidos.trim(), dni.trim().toUpperCase(),
                direccion.trim(), ibanCuenta.trim(), precioHora)));
    }

    /**
     * Cambia los datos de un trabajador (mismas reglas que {@link #alta}). El IBAN en blanco significa «no cambiarlo»:
     * nunca se lleva a la pantalla, así que el formulario no puede mostrarlo.
     *
     * @throws NoEncontradoException si no existe
     */
    public TrabajadorDto actualizar(long id, String nombre, String apellidos, String dni, String direccion,
                                    String ibanCuenta, BigDecimal precioHora) {
        Trabajador trabajador = trabajadores.buscar(id)
                .orElseThrow(() -> new NoEncontradoException("El trabajador no existe."));
        validar(id, nombre, apellidos, dni, direccion, precioHora);
        trabajador.setNombre(nombre.trim());
        trabajador.setApellidos(apellidos.trim());
        trabajador.setDni(dni.trim().toUpperCase());
        trabajador.setDireccion(direccion.trim());
        if (!esVacio(ibanCuenta)) {
            trabajador.setIbanCuenta(ibanCuenta.trim());
        }
        trabajador.setPrecioHora(precioHora);
        return Mapper.aDto(trabajadores.actualizar(trabajador));
    }

    /**
     * Borra un trabajador.
     *
     * @throws NoEncontradoException si no existe
     * @throws ReglaDeNegocioException si tiene servicios registrados
     */
    public void borrar(long id) {
        trabajadores.buscar(id).orElseThrow(() -> new NoEncontradoException("El trabajador no existe."));
        if (servicios.contarDelTrabajador(id) > 0) {
            throw new ReglaDeNegocioException("No se puede borrar un trabajador con servicios.");
        }
        trabajadores.borrar(id);
    }

    /** Reglas comunes de alta y actualización; {@code idPropio} es el trabajador que se edita (null si es nuevo). */
    private void validar(Long idPropio, String nombre, String apellidos, String dni, String direccion,
                         BigDecimal precioHora) {
        if (esVacio(nombre) || esVacio(apellidos) || esVacio(direccion)) {
            throw new ReglaDeNegocioException("Nombre, apellidos, dirección e IBAN son obligatorios.");
        }
        if (esVacio(dni) || !DNI.matcher(dni.trim()).matches()) {
            throw new ReglaDeNegocioException("El DNI debe tener 8 cifras y una letra.");
        }
        if (precioHora == null || precioHora.signum() <= 0) {
            throw new ReglaDeNegocioException("El precio por hora debe ser mayor que 0.");
        }
        boolean repetido = trabajadores.buscarPorDni(dni.trim().toUpperCase())
                .filter(otro -> !otro.getId().equals(idPropio)).isPresent();
        if (repetido) {
            throw new ReglaDeNegocioException("Ya existe un trabajador con ese DNI.");
        }
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
