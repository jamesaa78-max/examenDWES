package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Reservas con JPA (UT4). Las consultas llevan {@code join fetch r.apartamento}: el apartamento es perezoso
 * y, sin él, usarlo después de cerrar el EntityManager daría LazyInitializationException.
 */
public class ReservaDaoJpa implements ReservaDao {

    private final EntityManagerFactory emf;

    public ReservaDaoJpa(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Reserva guardar(Reserva reserva) {
        emf.runInTransaction(em -> em.persist(reserva));
        return reserva;
    }

    @Override
    public Optional<Reserva> buscar(long id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select r from Reserva r join fetch r.apartamento where r.id = :id", Reserva.class)
                    .setParameter("id", id).getResultList().stream().findFirst();
        }
    }

    @Override
    public List<Reserva> delApartamento(long apartamentoId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select r from Reserva r join fetch r.apartamento "
                            + "where r.apartamento.id = :apartamento order by r.entrada, r.id", Reserva.class)
                    .setParameter("apartamento", apartamentoId).getResultList();
        }
    }

    @Override
    public List<Reserva> confirmadasQueSolapan(long apartamentoId, LocalDate entrada, LocalDate salida) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select r from Reserva r join fetch r.apartamento "
                            + "where r.apartamento.id = :apartamento and r.estado = :estado "
                            + "and r.entrada < :salida and :entrada < r.salida order by r.entrada", Reserva.class)
                    .setParameter("apartamento", apartamentoId)
                    .setParameter("estado", EstadoReserva.CONFIRMADA)
                    .setParameter("entrada", entrada)
                    .setParameter("salida", salida)
                    .getResultList();
        }
    }

    /** Dirty checking (UT4): se carga la reserva dentro de la transacción y se cambia el estado; nadie llama a «guardar». */
    @Override
    public boolean cancelar(long id) {
        return emf.callInTransaction(em -> {
            Reserva reserva = em.find(Reserva.class, id);
            if (reserva == null) {
                return false;
            }
            reserva.setEstado(EstadoReserva.CANCELADA);
            return true;
        });
    }

    /** Una operación, una transacción (UT4): si algo falla, Hibernate hace rollback y no se cancela ninguna. */
    @Override
    public int cancelarTodasDelApartamento(long apartamentoId) {
        return emf.callInTransaction(em -> {
            List<Reserva> confirmadas = em.createQuery("select r from Reserva r "
                            + "where r.apartamento.id = :apartamento and r.estado = :estado", Reserva.class)
                    .setParameter("apartamento", apartamentoId)
                    .setParameter("estado", EstadoReserva.CONFIRMADA)
                    .getResultList();
            confirmadas.forEach(r -> r.setEstado(EstadoReserva.CANCELADA));
            return confirmadas.size();
        });
    }

    @Override
    public List<Reserva> todas() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select r from Reserva r join fetch r.apartamento order by r.entrada, r.id",
                    Reserva.class).getResultList();
        }
    }

    @Override
    public Reserva actualizar(Reserva reserva) {
        emf.callInTransaction(em -> em.merge(reserva));
        return reserva;
    }

    @Override
    public boolean borrar(long id) {
        return emf.callInTransaction(em -> {
            Reserva reserva = em.find(Reserva.class, id);
            if (reserva == null) {
                return false;
            }
            em.remove(reserva);
            return true;
        });
    }

    @Override
    public List<Apartamento> apartamentosOcupados(LocalDate entrada, LocalDate salida) {
        try (EntityManager em = emf.createEntityManager()) {
            List<Reserva> solapadas = em.createQuery("select r from Reserva r join fetch r.apartamento "
                            + "where r.estado = :estado and r.entrada < :salida and :entrada < r.salida "
                            + "order by r.entrada", Reserva.class)
                    .setParameter("estado", EstadoReserva.CONFIRMADA)
                    .setParameter("entrada", entrada)
                    .setParameter("salida", salida)
                    .getResultList();
            List<Apartamento> ocupados = new ArrayList<>();
            for (Reserva reserva : solapadas) {
                Apartamento apartamento = reserva.getApartamento();
                boolean yaEsta = ocupados.stream()
                        .anyMatch(otro -> otro.getId().equals(apartamento.getId()));
                if (!yaEsta) {
                    ocupados.add(apartamento);
                }
            }
            ocupados.sort(Comparator.comparing(Apartamento::getNombre));
            return ocupados;
        }
    }

    @Override
    public long nochesConfirmadas(long apartamentoId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select r from Reserva r where r.apartamento.id = :apartamento "
                            + "and r.estado = :estado", Reserva.class)
                    .setParameter("apartamento", apartamentoId)
                    .setParameter("estado", EstadoReserva.CONFIRMADA)
                    .getResultList().stream().mapToLong(Reserva::noches).sum();
        }
    }
}
