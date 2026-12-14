package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Servicio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Servicios con JPA (UT4). Trabajador y apartamento son perezosos: se traen con {@code join fetch}. */
public class ServicioDaoJpa implements ServicioDao {

    private final EntityManagerFactory emf;

    public ServicioDaoJpa(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Servicio guardar(Servicio servicio) {
        emf.runInTransaction(em -> em.persist(servicio));
        return servicio;
    }

    @Override
    public Optional<Servicio> buscar(long id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select s from Servicio s join fetch s.trabajador join fetch s.apartamento "
                            + "where s.id = :id", Servicio.class)
                    .setParameter("id", id).getResultList().stream().findFirst();
        }
    }

    @Override
    public Map<String, Long> minutosPorApartamento() {
        try (EntityManager em = emf.createEntityManager()) {
            List<Object[]> filas = em.createQuery("select a.nombre, sum(s.minutos) from Servicio s "
                    + "join s.apartamento a group by a.nombre order by a.nombre", Object[].class).getResultList();
            Map<String, Long> total = new LinkedHashMap<>();
            for (Object[] fila : filas) {
                total.put((String) fila[0], ((Number) fila[1]).longValue());
            }
            return total;
        }
    }

    @Override
    public List<Servicio> todos() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select s from Servicio s join fetch s.trabajador join fetch s.apartamento "
                    + "order by s.id", Servicio.class).getResultList();
        }
    }

    @Override
    public Servicio actualizar(Servicio servicio) {
        emf.callInTransaction(em -> em.merge(servicio));
        return servicio;
    }

    @Override
    public boolean borrar(long id) {
        return emf.callInTransaction(em -> {
            Servicio servicio = em.find(Servicio.class, id);
            if (servicio == null) {
                return false;
            }
            em.remove(servicio);
            return true;
        });
    }

    @Override
    public long contarDelApartamento(long apartamentoId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select count(s) from Servicio s where s.apartamento.id = :id", Long.class)
                    .setParameter("id", apartamentoId).getSingleResult();
        }
    }

    @Override
    public long contarDelTrabajador(long trabajadorId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select count(s) from Servicio s where s.trabajador.id = :id", Long.class)
                    .setParameter("id", trabajadorId).getSingleResult();
        }
    }
}
