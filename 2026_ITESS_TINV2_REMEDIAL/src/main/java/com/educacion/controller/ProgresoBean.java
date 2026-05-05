package com.educacion.controller;

import com.educacion.model.Progreso;
import com.educacion.model.Resultado;
import com.educacion.model.Usuario;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.Serializable;
import java.util.List;

@Named("progresoBean")
@ViewScoped
public class ProgresoBean implements Serializable {

    private Progreso progresoGeneral;
    private List<Resultado> historialReciente;
    private Usuario usuarioActual;
    
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatematicoPU");

    @PostConstruct
    public void init() {
        usuarioActual = obtenerUsuarioDeSesion();
        if (usuarioActual != null) {
            cargarDatos();
        }
    }

    private void cargarDatos() {
        EntityManager em = emf.createEntityManager();
        try {
            // 1. Cargar el progreso general (totales)
            progresoGeneral = em.createQuery("SELECT p FROM Progreso p WHERE p.usuario.id = :uid", Progreso.class)
                    .setParameter("uid", usuarioActual.getId())
                    .getSingleResult();

            // 2. Cargar los últimos 10 resultados del historial
            historialReciente = em.createQuery("SELECT r FROM Resultado r WHERE r.usuario.id = :uid ORDER BY r.id DESC", Resultado.class)
                    .setParameter("uid", usuarioActual.getId())
                    .setMaxResults(10)
                    .getResultList();
        } catch (Exception e) {
            System.out.println("Error cargando progreso: " + e.getMessage());
        } finally {
            em.close();
        }
    }

    private Usuario obtenerUsuarioDeSesion() {
        FacesContext context = FacesContext.getCurrentInstance();
        LoginBean login = context.getApplication().evaluateExpressionGet(context, "#{loginBean}", LoginBean.class);
        return (login != null) ? login.getUsuarioLogueado() : null;
    }

    // Getters
    public Progreso getProgresoGeneral() { return progresoGeneral; }
    public List<Resultado> getHistorialReciente() { return historialReciente; }
    public Usuario getUsuarioActual() { return usuarioActual; }
}