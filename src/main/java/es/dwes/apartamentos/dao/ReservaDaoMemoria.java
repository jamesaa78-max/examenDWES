package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Reservas guardadas en un mapa: sin base de datos, para probar la lógica rápido. */
public class ReservaDaoMemoria implements ReservaDao {

    private final Map<Long, Reserva> reservas = new TreeMap<>();
    private long siguienteId = 1;

    @Override
    public Reserva guardar(Reserva reserva) {
        reserva.setId(siguienteId++);
        reservas.put(reserva.getId(), reserva);
        return reserva;
    }

    @Override
    public Optional<Reserva> buscar(long id) {
        return Optional.ofNullable(reservas.get(id));
    }

    @Override
    public List<Reserva> delApartamento(long apartamentoId) {
        return reservas.values().stream()
                .filter(r -> r.getApartamento().getId().equals(apartamentoId))
                .sorted(Comparator.comparing(Reserva::getEntrada).thenComparing(Reserva::getId))
                .toList();
    }

    @Override
    public List<Reserva> confirmadasQueSolapan(long apartamentoId, LocalDate entrada, LocalDate salida) {
        return delApartamento(apartamentoId).stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA && r.solapaCon(entrada, salida))
                .toList();
    }

    @Override
    public boolean cancelar(long id) {
        Reserva reserva = reservas.get(id);
        if (reserva == null) {
            return false;
        }
        reserva.setEstado(EstadoReserva.CANCELADA);
        return true;
    }

    @Override
    public int cancelarTodasDelApartamento(long apartamentoId) {
        List<Reserva> confirmadas = delApartamento(apartamentoId).stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA).toList();
        confirmadas.forEach(r -> r.setEstado(EstadoReserva.CANCELADA));
        return confirmadas.size();
    }

    @Override
    public List<Reserva> todas() {
        return reservas.values().stream()
                .sorted(Comparator.comparing(Reserva::getEntrada).thenComparing(Reserva::getId))
                .toList();
    }

    @Override
    public Reserva actualizar(Reserva reserva) {
        reservas.put(reserva.getId(), reserva);
        return reserva;
    }

    @Override
    public boolean borrar(long id) {
        return reservas.remove(id) != null;
    }

    @Override
    public List<Apartamento> apartamentosOcupados(LocalDate entrada, LocalDate salida) {
        List<Apartamento> ocupados = new ArrayList<>();
        for (Reserva reserva : reservas.values()) {
            if (reserva.getEstado() == EstadoReserva.CONFIRMADA && reserva.solapaCon(entrada, salida)) {
                Apartamento apartamento = reserva.getApartamento();
                boolean yaEsta = ocupados.stream()
                        .anyMatch(otro -> otro.getId().equals(apartamento.getId()));
                if (!yaEsta) {
                    ocupados.add(apartamento);
                }
            }
        }
        ocupados.sort(Comparator.comparing(Apartamento::getNombre));
        return ocupados;
    }

    @Override
    public long nochesConfirmadas(long apartamentoId) {
        return delApartamento(apartamentoId).stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA)
                .mapToLong(Reserva::noches)
                .sum();
    }
}
