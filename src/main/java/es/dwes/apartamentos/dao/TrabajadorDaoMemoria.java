package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Trabajador;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Trabajadores guardados en un mapa: sin base de datos, para probar la lógica rápido. */
public class TrabajadorDaoMemoria implements TrabajadorDao {

    private final Map<Long, Trabajador> trabajadores = new TreeMap<>();
    private long siguienteId = 1;

    @Override
    public Trabajador guardar(Trabajador trabajador) {
        trabajador.setId(siguienteId++);
        trabajadores.put(trabajador.getId(), trabajador);
        return trabajador;
    }

    @Override
    public Optional<Trabajador> buscar(long id) {
        return Optional.ofNullable(trabajadores.get(id));
    }

    @Override
    public Optional<Trabajador> buscarPorDni(String dni) {
        return trabajadores.values().stream().filter(t -> t.getDni().equals(dni)).findFirst();
    }

    @Override
    public List<Trabajador> todos() {
        return trabajadores.values().stream()
                .sorted(Comparator.comparing(Trabajador::getApellidos).thenComparing(Trabajador::getNombre))
                .toList();
    }

    @Override
    public Trabajador actualizar(Trabajador trabajador) {
        trabajadores.put(trabajador.getId(), trabajador);
        return trabajador;
    }

    @Override
    public boolean borrar(long id) {
        return trabajadores.remove(id) != null;
    }
}
