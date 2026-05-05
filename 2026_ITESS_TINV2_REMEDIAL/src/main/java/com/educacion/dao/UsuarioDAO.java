package com.educacion.dao;

import com.educacion.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.NoResultException;


@ApplicationScoped
public class UsuarioDAO {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatematicoPU");

    public Usuario validarLogin(String username, String password) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.username = :user AND u.password = :pass", Usuario.class)
                     .setParameter("user", username)
                     .setParameter("pass", password)
                     .getSingleResult();
        } catch (NoResultException e) {
            return null; // Usuario o contraseña incorrectos
        } finally {
            em.close();
        }
    }
    public void registrar(Usuario usuario) throws Exception {
    EntityManager em = emf.createEntityManager();
    try {
        em.getTransaction().begin();
        em.persist(usuario);
        em.getTransaction().commit();
    } catch (Exception e) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        throw e; // Lanzamos el error para que el Bean lo maneje
    } finally {
        em.close();
    }
}
}

