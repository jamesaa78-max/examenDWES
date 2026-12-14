package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Apartamentos guardados en un mapa: sin base de datos, para probar la lógica rápido. */
public class ApartamentoDaoMemoria implements ApartamentoDao {

    private final Map<Long, Apartamento> apartamentos = new TreeMap<>();
    private long siguienteId = 1;

    @Override
    public Apartamento guardar(Apartamento apartamento) {
        apartamento.setId(siguienteId++);
        apartamentos.put(apartamento.getId(), apartamento);
        return apartamento;
    }

    @Override
    public Optional<Apartamento> buscar(long id) {
        return Optional.ofNullable(apartamentos.get(id));
    }

    @Override
    public Optional<Apartamento> buscarPorNombre(String nombre) {
        return apartamentos.values().stream().filter(a -> a.getNombre().equals(nombre)).findFirst();
    }

    @Override
    public List<Apartamento> todos() {
        return apartamentos.values().stream().sorted(Comparator.comparing(Apartamento::getNombre)).toList();
    }

    @Override
    public List<Apartamento> deLaCiudad(String ciudad) {
        return todos().stream().filter(a -> a.getCiudad().equals(ciudad)).toList();
    }

    @Override
    public Apartamento actualizar(Apartamento apartamento) {
        apartamentos.put(apartamento.getId(), apartamento);
        return apartamento;
    }

    @Override
    public boolean borrar(long id) {
        return apartamentos.remove(id) != null;
    }
}
