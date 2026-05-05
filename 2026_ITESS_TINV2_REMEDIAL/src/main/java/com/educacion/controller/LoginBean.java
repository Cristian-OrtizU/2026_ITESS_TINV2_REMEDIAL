package com.educacion.controller;

import com.educacion.model.Usuario;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.Serializable;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private String usuario; // Nombre de usuario del form
    private String contrasena; // Password del form
    private Usuario usuarioLogueado; // Objeto que traeremos de la BD

    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatematicoPU");

   public String iniciarSesion() {
    EntityManager em = emf.createEntityManager();
    try {
        // Imprimimos en consola para que veas qué está recibiendo Java
        System.out.println("Intentando login con Usuario: [" + usuario + "] y Pass: [" + contrasena + "]");

        // Usamos una consulta más sencilla
        String consulta = "SELECT u FROM Usuario u WHERE u.username = :user AND u.password = :pass";
        
        usuarioLogueado = em.createQuery(consulta, Usuario.class)
                .setParameter("user", usuario.trim()) // .trim() quita espacios accidentales
                .setParameter("pass", contrasena.trim())
                .getSingleResult();

        if (usuarioLogueado != null) {
            System.out.println("¡Login Exitoso para: " + usuarioLogueado.getUsername());
            return "dashboard?faces-redirect=true";
        }
    } catch (Exception e) {
        System.out.println("Error en Login: " + e.getMessage());
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acceso denegado", "No se encontró el usuario en la BD"));
    } finally {
        em.close();
    }
    return null;
}

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }

    // Getters y Setters
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public Usuario getUsuarioLogueado() { return usuarioLogueado; }
}