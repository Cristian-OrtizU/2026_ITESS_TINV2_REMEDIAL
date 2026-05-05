package com.educacion.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "progreso")
public class Progreso implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_intentos")
    private Integer totalIntentos = 0;

    @Column(name = "total_aciertos")
    private Integer totalAciertos = 0;

    @Column(name = "porcentaje")
    private Double porcentaje = 0.0;

    @OneToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id", nullable = false, unique = true)
    private Usuario usuario;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getTotalIntentos() { return totalIntentos; }
    public void setTotalIntentos(Integer totalIntentos) { this.totalIntentos = totalIntentos; }
    public Integer getTotalAciertos() { return totalAciertos; }
    public void setTotalAciertos(Integer totalAciertos) { this.totalAciertos = totalAciertos; }
    public Double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(Double porcentaje) { this.porcentaje = porcentaje; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}