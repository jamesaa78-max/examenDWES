package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import java.util.List;
import java.util.Optional;

/** Qué se puede hacer con los apartamentos. Hay tres implementaciones: memoria, JDBC y JPA. */
public interface ApartamentoDao {

    /** Guarda el apartamento y lo devuelve con su id. */
    Apartamento guardar(Apartamento apartamento);

    Optional<Apartamento> buscar(long id);

    /** El apartamento con ese nombre exacto (el nombre no se repite). */
    Optional<Apartamento> buscarPorNombre(String nombre);

    /** Guarda los cambios de un apartamento que ya existe (el id manda) y lo devuelve. */
    Apartamento actualizar(Apartamento apartamento);

    /** Borra el apartamento. {@code false} si no existe. Si tiene reservas o servicios, la base de datos lo impide. */
    boolean borrar(long id);

    /** Todos, ordenados por nombre. */
    List<Apartamento> todos();

    /** Los de esa ciudad (nombre exacto), ordenados por nombre. */
    List<Apartamento> deLaCiudad(String ciudad);
}
