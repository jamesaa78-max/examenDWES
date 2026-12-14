package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Servicio;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Qué se puede hacer con los servicios. Hay tres implementaciones: memoria, JDBC y JPA. */
public interface ServicioDao {

    /** Guarda el servicio y lo devuelve con su id. */
    Servicio guardar(Servicio servicio);

    /** El servicio con ese id, con su trabajador y su apartamento ya cargados. */
    Optional<Servicio> buscar(long id);

    /** Todos los servicios, con trabajador y apartamento cargados, ordenados por id. */
    List<Servicio> todos();

    /** Guarda los cambios de un servicio que ya existe (el id manda) y lo devuelve. */
    Servicio actualizar(Servicio servicio);

    /** Borra el servicio. {@code false} si no existe. */
    boolean borrar(long id);

    /** Cuántos servicios se han hecho en ese apartamento. */
    long contarDelApartamento(long apartamentoId);

    /** Cuántos servicios ha hecho ese trabajador. */
    long contarDelTrabajador(long trabajadorId);

    /** Minutos totales por nombre de apartamento (solo los que tienen servicios), ordenado por nombre. */
    Map<String, Long> minutosPorApartamento();
}
