package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Trabajador;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Optional;

/** Trabajadores con JPA (UT4). */
public class TrabajadorDaoJpa implements TrabajadorDao {

    private final EntityManagerFactory emf;

    public TrabajadorDaoJpa(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Trabajador guardar(Trabajador trabajador) {
        emf.runInTransaction(em -> em.persist(trabajador));
        return trabajador;
    }

    @Override
    public Optional<Trabajador> buscar(long id) {
        try (EntityManager em = emf.createEntityManager()) {
            return Optional.ofNullable(em.find(Trabajador.class, id));
        }
    }

    @Override
    public Optional<Trabajador> buscarPorDni(String dni) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select t from Trabajador t where t.dni = :dni", Trabajador.class)
                    .setParameter("dni", dni).getResultList().stream().findFirst();
        }
    }

    @Override
    public List<Trabajador> todos() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select t from Trabajador t order by t.apellidos, t.nombre", Trabajador.class)
                    .getResultList();
        }
    }

    @Override
    public Trabajador actualizar(Trabajador trabajador) {
        return emf.callInTransaction(em -> em.merge(trabajador));
    }

    @Override
    public boolean borrar(long id) {
        return emf.callInTransaction(em -> {
            Trabajador trabajador = em.find(Trabajador.class, id);
            if (trabajador == null) {
                return false;
            }
            em.remove(trabajador);
            return true;
        });
    }
}
