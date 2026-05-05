package com.educacion.controller;

import com.educacion.model.Progreso;
import com.educacion.model.Resultado;
import com.educacion.model.Usuario;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.Serializable;
import java.util.Random;
import org.primefaces.PrimeFaces;

@Named("juegoBean")
@SessionScoped
public class JuegoBean implements Serializable {

    // Quitamos @Inject para evitar que truene el servidor si falla la inyección
   private Usuario obtenerUsuarioDeSesion() {
    try {
        FacesContext context = FacesContext.getCurrentInstance();
        // Intentamos obtenerlo por el nombre que definimos en @Named
        LoginBean login = context.getApplication().evaluateExpressionGet(context, "#{loginBean}", LoginBean.class);
        
        if (login != null && login.getUsuarioLogueado() != null) {
            return login.getUsuarioLogueado();
        }
    } catch (Exception e) {
        System.out.println("Error al recuperar sesión: " + e.getMessage());
    }
    return null;
}

    private int nivelActual = 1;
    private int progreso = 0;
    private String ecuacionVisual;
    private Integer respuesta; 
    private int resultadoCorrecto; 
    private int ultimoNumA;
    private int ultimoNumB;

    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("MatematicoPU");

    @PostConstruct
    public void init() {
        Usuario u = obtenerUsuarioDeSesion();
        if (u != null) {
            this.nivelActual = u.getNivelActual();
        }
        generarReto();
    }

    public void generarReto() {
        Random rand = new Random();
        int numA, numB;
        if (nivelActual == 1) {
            numA = rand.nextInt(10) + 1; numB = rand.nextInt(10) + 1;
            resultadoCorrecto = numA + numB;
            ecuacionVisual = numA + " + " + numB + " = ?";
        } else if (nivelActual == 2) {
            numA = rand.nextInt(20) + 10; numB = rand.nextInt(10) + 1;
            resultadoCorrecto = numA - numB;
            ecuacionVisual = numA + " - " + numB + " = ?";
        } else {
            numA = rand.nextInt(10) + 1; numB = rand.nextInt(10) + 1;
            resultadoCorrecto = numA * numB;
            ecuacionVisual = numA + " \\times " + numB + " = ?"; 
        }
        this.ultimoNumA = numA; this.ultimoNumB = numB;
        respuesta = null; 
    }

    public void validar() {
    boolean esCorrecto = (respuesta != null && respuesta == resultadoCorrecto);
    Usuario u = obtenerUsuarioDeSesion();

    if (u != null) {
        System.out.println("SISTEMA: Usuario detectado: " + u.getUsername() + ". Guardando datos...");
        guardarEnHistorial(u, esCorrecto);
        actualizarEstadisticas(u, esCorrecto);
    } else {
        // SI VES ESTO EN LA CONSOLA, es que la sesión se perdió
        System.out.println("SISTEMA ERROR: No se detectó usuario en sesión. Los datos NO se guardarán.");
    }

    if (esCorrecto) {
        progreso += 20; 
        if (progreso >= 100) {
            progreso = 0;
            nivelActual++; 
            if (u != null) actualizarNivelUsuario(u);
        }
        generarReto(); 
    }
    PrimeFaces.current().ajax().addCallbackParam("esCorrecto", esCorrecto);
}

    private void guardarEnHistorial(Usuario u, boolean correcto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Resultado r = new Resultado();
            r.setUsuario(u);
            r.setNumeroA(ultimoNumA); r.setNumeroB(ultimoNumB);
            r.setRespuestaUsuario(respuesta); r.setCorrecto(correcto);
            em.persist(r);
            em.getTransaction().commit();
        } catch (Exception e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); }
        finally { em.close(); }
    }

    private void actualizarEstadisticas(Usuario u, boolean correcto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Progreso p = em.createQuery("SELECT p FROM Progreso p WHERE p.usuario.id = :uid", Progreso.class)
                    .setParameter("uid", u.getId()).getSingleResult();
            p.setTotalIntentos(p.getTotalIntentos() + 1);
            if (correcto) p.setTotalAciertos(p.getTotalAciertos() + 1);
            if (p.getTotalIntentos() > 0) {
                double porc = (p.getTotalAciertos() * 100.0) / p.getTotalIntentos();
                p.setPorcentaje(Math.round(porc * 100.0) / 100.0);
            }
            em.merge(p);
            em.getTransaction().commit();
        } catch (Exception e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); }
        finally { em.close(); }
    }

    private void actualizarNivelUsuario(Usuario u) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Usuario userDB = em.find(Usuario.class, u.getId());
            userDB.setNivelActual(this.nivelActual);
            em.merge(userDB);
            em.getTransaction().commit();
            u.setNivelActual(this.nivelActual);
        } catch (Exception e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); }
        finally { em.close(); }
    }

    public int getNivelActual() { return nivelActual; }
    public void setNivelActual(int nivel) { this.nivelActual = nivel; }
    public int getProgreso() { return progreso; }
    public void setProgreso(int p) { this.progreso = p; }
    public String getEcuacionVisual() { return ecuacionVisual; }
    public Integer getRespuesta() { return respuesta; }
    public void setRespuesta(Integer r) { this.respuesta = r; }
}