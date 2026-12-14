package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ApartamentoDao;
import es.dwes.apartamentos.dao.ReservaDao;
import es.dwes.apartamentos.dao.ServicioDao;
import es.dwes.apartamentos.modelo.Apartamento;
import java.math.BigDecimal;
import java.util.List;

/** Las reglas de los apartamentos (UT3). */
public class ApartamentoService {

    public static final int MAX_PLAZAS = 20;

    private final ApartamentoDao apartamentos;
    private final ReservaDao reservas;
    private final ServicioDao servicios;

    public ApartamentoService(ApartamentoDao apartamentos, ReservaDao reservas, ServicioDao servicios) {
        this.apartamentos = apartamentos;
        this.reservas = reservas;
        this.servicios = servicios;
    }

    /** Todos los apartamentos, o solo los de una ciudad si se da (en blanco = todos). */
    public List<ApartamentoDto> listar(String ciudad) {
        var lista = (ciudad == null || ciudad.isBlank()) ? apartamentos.todos() : apartamentos.deLaCiudad(ciudad.trim());
        return lista.stream().map(Mapper::aDto).toList();
    }

    public ApartamentoDto buscar(long id) {
        return Mapper.aDto(apartamentos.buscar(id)
                .orElseThrow(() -> new NoEncontradoException("El apartamento no existe.")));
    }

    /**
     * Da de alta un apartamento.
     *
     * @throws ReglaDeNegocioException si falta el nombre o la ciudad, si las plazas no van de 1 a 20, si el precio
     *         no es positivo o si ya hay un apartamento con ese nombre
     */
    public ApartamentoDto crear(String nombre, String ciudad, int plazas, BigDecimal precioNoche, boolean petFriendly) {
        validar(null, nombre, ciudad, plazas, precioNoche);
        return Mapper.aDto(apartamentos.guardar(
                new Apartamento(nombre.trim(), ciudad.trim(), plazas, precioNoche, petFriendly)));
    }

    /**
     * Cambia los datos de un apartamento (mismas reglas que {@link #crear}; el nombre puede quedarse como está).
     *
     * @throws NoEncontradoException si no existe
     */
    public ApartamentoDto actualizar(long id, String nombre, String ciudad, int plazas, BigDecimal precioNoche,
                                     boolean petFriendly) {
        Apartamento apartamento = apartamentos.buscar(id)
                .orElseThrow(() -> new NoEncontradoException("El apartamento no existe."));
        validar(id, nombre, ciudad, plazas, precioNoche);
        apartamento.setNombre(nombre.trim());
        apartamento.setCiudad(ciudad.trim());
        apartamento.setPlazas(plazas);
        apartamento.setPrecioNoche(precioNoche);
        apartamento.setPetFriendly(petFriendly);
        return Mapper.aDto(apartamentos.actualizar(apartamento));
    }

    /**
     * Borra un apartamento.
     *
     * @throws NoEncontradoException si no existe
     * @throws ReglaDeNegocioException si tiene reservas o servicios (para dejar de usarlo, ciérralo)
     */
    public void borrar(long id) {
        apartamentos.buscar(id).orElseThrow(() -> new NoEncontradoException("El apartamento no existe."));
        if (!reservas.delApartamento(id).isEmpty() || servicios.contarDelApartamento(id) > 0) {
            throw new ReglaDeNegocioException("No se puede borrar un apartamento con reservas o servicios.");
        }
        apartamentos.borrar(id);
    }

    /**
     * Cierra el apartamento (obras, venta...): cancela todas sus reservas confirmadas, todas o ninguna.
     *
     * @return cuántas reservas se han cancelado
     * @throws NoEncontradoException si el apartamento no existe
     */
    public int cerrar(long apartamentoId) {
        apartamentos.buscar(apartamentoId).orElseThrow(() -> new NoEncontradoException("El apartamento no existe."));
        return reservas.cancelarTodasDelApartamento(apartamentoId);
    }

    /** Reglas de forma y de unicidad; {@code idPropio} es el del apartamento que se edita (null si es nuevo). */
    private void validar(Long idPropio, String nombre, String ciudad, int plazas, BigDecimal precioNoche) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaDeNegocioException("El nombre es obligatorio.");
        }
        if (ciudad == null || ciudad.isBlank()) {
            throw new ReglaDeNegocioException("La ciudad es obligatoria.");
        }
        if (plazas < 1 || plazas > MAX_PLAZAS) {
            throw new ReglaDeNegocioException("Las plazas deben estar entre 1 y " + MAX_PLAZAS + ".");
        }
        if (precioNoche == null || precioNoche.signum() <= 0) {
            throw new ReglaDeNegocioException("El precio por noche debe ser mayor que 0.");
        }
        boolean repetido = apartamentos.buscarPorNombre(nombre.trim())
                .filter(otro -> !otro.getId().equals(idPropio)).isPresent();
        if (repetido) {
            throw new ReglaDeNegocioException("Ya existe un apartamento con ese nombre.");
        }
    }
}
