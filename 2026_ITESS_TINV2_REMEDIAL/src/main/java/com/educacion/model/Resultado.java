package com.educacion.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "resultados")
public class Resultado implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_a") private Integer numeroA;
    @Column(name = "numero_b") private Integer numeroB;
    @Column(name = "respuesta_usuario") private Integer respuestaUsuario;
    @Column(name = "correcto") private Boolean correcto;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_intento", insertable = false, updatable = false)
    private Date fechaIntento;

    @ManyToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id", nullable = false)
    private Usuario usuario;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNumeroA() { return numeroA; }
    public void setNumeroA(Integer numeroA) { this.numeroA = numeroA; }
    public Integer getNumeroB() { return numeroB; }
    public void setNumeroB(Integer numeroB) { this.numeroB = numeroB; }
    public Integer getRespuestaUsuario() { return respuestaUsuario; }
    public void setRespuestaUsuario(Integer respuestaUsuario) { this.respuestaUsuario = respuestaUsuario; }
    public Boolean getCorrecto() { return correcto; }
    public void setCorrecto(Boolean correcto) { this.correcto = correcto; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}