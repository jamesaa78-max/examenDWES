package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Servicio;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Servicios guardados en un mapa: sin base de datos, para probar la lógica rápido. */
public class ServicioDaoMemoria implements ServicioDao {

    private final Map<Long, Servicio> servicios = new TreeMap<>();
    private long siguienteId = 1;

    @Override
    public Servicio guardar(Servicio servicio) {
        servicio.setId(siguienteId++);
        servicios.put(servicio.getId(), servicio);
        return servicio;
    }

    @Override
    public Optional<Servicio> buscar(long id) {
        return Optional.ofNullable(servicios.get(id));
    }

    @Override
    public Map<String, Long> minutosPorApartamento() {
        Map<String, Long> total = new TreeMap<>();
        servicios.values().forEach(s -> total.merge(s.getApartamento().getNombre(), (long) s.getMinutos(), Long::sum));
        return total;
    }

    @Override
    public List<Servicio> todos() {
        return List.copyOf(servicios.values());
    }

    @Override
    public Servicio actualizar(Servicio servicio) {
        servicios.put(servicio.getId(), servicio);
        return servicio;
    }

    @Override
    public boolean borrar(long id) {
        return servicios.remove(id) != null;
    }

    @Override
    public long contarDelApartamento(long apartamentoId) {
        return servicios.values().stream().filter(s -> s.getApartamento().getId().equals(apartamentoId)).count();
    }

    @Override
    public long contarDelTrabajador(long trabajadorId) {
        return servicios.values().stream().filter(s -> s.getTrabajador().getId().equals(trabajadorId)).count();
    }
}
