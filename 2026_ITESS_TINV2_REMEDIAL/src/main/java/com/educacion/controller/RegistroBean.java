package com.educacion.controller;

import com.educacion.model.Progreso;
import com.educacion.model.Usuario;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@Named("registroBean")
@RequestScoped
public class RegistroBean {

    private Usuario nuevoUsuario = new Usuario();
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatematicoPU");

    public String registrar() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            
            // Guardamos al usuario
            em.persist(nuevoUsuario);
            em.flush(); 

            // Creamos su progreso inicial
            Progreso p = new Progreso();
            p.setUsuario(nuevoUsuario);
            p.setTotalIntentos(0);
            p.setTotalAciertos(0);
            p.setPorcentaje(0.0);
            em.persist(p);

            em.getTransaction().commit();
            return "login?faces-redirect=true";
        } 
        
        // En RegistroBean.java
 catch (Exception e) {
    if (em.getTransaction().isActive()) em.getTransaction().rollback();
    
    // ESTO NOS DIRÁ LA VERDAD EN LA PANTALLA:
    String errorReal = e.getMessage();
    if (e.getCause() != null) errorReal += " - CAUSA: " + e.getCause().getMessage();
    
    FacesContext.getCurrentInstance().addMessage(null, 
        new FacesMessage(FacesMessage.SEVERITY_ERROR, "ERROR REAL:", errorReal));
    
    e.printStackTrace(); // Esto manda el error detallado a la consola de abajo
    return null;
}
        
        finally {
            em.close();
        }
    }

    public Usuario getNuevoUsuario() { return nuevoUsuario; }
    public void setNuevoUsuario(Usuario nuevoUsuario) { this.nuevoUsuario = nuevoUsuario; }
}