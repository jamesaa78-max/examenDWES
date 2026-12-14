package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Apartamento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Optional;

/** Apartamentos con JPA (UT4): JPQL con parámetros con nombre. */
public class ApartamentoDaoJpa implements ApartamentoDao {

    private final EntityManagerFactory emf;

    public ApartamentoDaoJpa(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Apartamento guardar(Apartamento apartamento) {
        emf.runInTransaction(em -> em.persist(apartamento));
        return apartamento;
    }

    @Override
    public Optional<Apartamento> buscar(long id) {
        try (EntityManager em = emf.createEntityManager()) {
            return Optional.ofNullable(em.find(Apartamento.class, id));
        }
    }

    @Override
    public Optional<Apartamento> buscarPorNombre(String nombre) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select a from Apartamento a where a.nombre = :nombre", Apartamento.class)
                    .setParameter("nombre", nombre).getResultList().stream().findFirst();
        }
    }

    @Override
    public List<Apartamento> todos() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select a from Apartamento a order by a.nombre", Apartamento.class).getResultList();
        }
    }

    @Override
    public List<Apartamento> deLaCiudad(String ciudad) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select a from Apartamento a where a.ciudad = :ciudad order by a.nombre",
                            Apartamento.class)
                    .setParameter("ciudad", ciudad).getResultList();
        }
    }

    /** {@code merge}: copia el objeto suelto (detached) sobre el que gestiona Hibernate y guarda los cambios. */
    @Override
    public Apartamento actualizar(Apartamento apartamento) {
        return emf.callInTransaction(em -> em.merge(apartamento));
    }

    @Override
    public boolean borrar(long id) {
        return emf.callInTransaction(em -> {
            Apartamento apartamento = em.find(Apartamento.class, id);
            if (apartamento == null) {
                return false;
            }
            em.remove(apartamento);
            return true;
        });
    }
}
