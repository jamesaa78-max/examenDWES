package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ApartamentoDao;
import es.dwes.apartamentos.dao.ServicioDao;
import es.dwes.apartamentos.dao.TrabajadorDao;
import es.dwes.apartamentos.modelo.Servicio;
import java.util.List;
import java.util.Map;

/** Las reglas de los servicios (UT3): registrar lo que ha hecho un trabajador y calcular lo que se le debe. */
public class ServicioService {

    public static final int MIN_MINUTOS = 1;
    public static final int MAX_MINUTOS = 480;

    private final TrabajadorDao trabajadores;
    private final ApartamentoDao apartamentos;
    private final ServicioDao servicios;

    public ServicioService(TrabajadorDao trabajadores, ApartamentoDao apartamentos, ServicioDao servicios) {
        this.trabajadores = trabajadores;
        this.apartamentos = apartamentos;
        this.servicios = servicios;
    }

    /** Minutos totales por apartamento (solo los que tienen servicios), por nombre. */
    public Map<String, Long> minutosPorApartamento() {
        return servicios.minutosPorApartamento();
    }

    /** Todos los servicios de todos los trabajadores, por id. */
    public List<ServicioDto> listar() {
        return servicios.todos().stream().map(Mapper::aDto).toList();
    }

    public ServicioDto buscar(long id) {
        return Mapper.aDto(servicios.buscar(id).orElseThrow(() -> new NoEncontradoException("El servicio no existe.")));
    }

    /**
     * Cambia un servicio (quién lo hizo, dónde, qué fue y cuánto tardó). Mismas reglas que al registrarlo.
     *
     * @throws NoEncontradoException si el servicio no existe
     * @throws ReglaDeNegocioException si el nombre está en blanco, los minutos no van de 1 a 480 o el trabajador
     *         o el apartamento no existen
     */
    public ServicioDto actualizar(long id, Long trabajadorId, Long apartamentoId, String nombreServicio, int minutos) {
        Servicio servicio = servicios.buscar(id).orElseThrow(() -> new NoEncontradoException("El servicio no existe."));
        if (nombreServicio == null || nombreServicio.isBlank()) {
            throw new ReglaDeNegocioException("El nombre del servicio es obligatorio.");
        }
        if (minutos < MIN_MINUTOS || minutos > MAX_MINUTOS) {
            throw new ReglaDeNegocioException("Los minutos deben estar entre 1 y 480.");
        }
        servicio.setTrabajador(trabajadores.buscar(trabajadorId)
                .orElseThrow(() -> new ReglaDeNegocioException("El trabajador no existe.")));
        servicio.setApartamento(apartamentos.buscar(apartamentoId)
                .orElseThrow(() -> new ReglaDeNegocioException("El apartamento no existe.")));
        servicio.setNombreServicio(nombreServicio.trim());
        servicio.setMinutos(minutos);
        return Mapper.aDto(servicios.actualizar(servicio));
    }

    /**
     * Borra un servicio.
     *
     * @throws NoEncontradoException si no existe
     */
    public void borrar(long id) {
        servicios.buscar(id).orElseThrow(() -> new NoEncontradoException("El servicio no existe."));
        servicios.borrar(id);
    }
}
