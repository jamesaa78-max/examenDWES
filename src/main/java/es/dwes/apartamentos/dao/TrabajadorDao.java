package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Trabajador;
import java.util.List;
import java.util.Optional;

/** Qué se puede hacer con los trabajadores. Hay tres implementaciones: memoria, JDBC y JPA. */
public interface TrabajadorDao {

    /** Guarda el trabajador y lo devuelve con su id. */
    Trabajador guardar(Trabajador trabajador);

    Optional<Trabajador> buscar(long id);

    /** El trabajador con ese DNI exacto (el DNI no se repite). */
    Optional<Trabajador> buscarPorDni(String dni);

    /** Guarda los cambios de un trabajador que ya existe (el id manda) y lo devuelve. */
    Trabajador actualizar(Trabajador trabajador);

    /** Borra el trabajador. {@code false} si no existe. Si tiene servicios, la base de datos lo impide. */
    boolean borrar(long id);

    /** Todos, ordenados por apellidos y luego por nombre. */
    List<Trabajador> todos();
}
