package com.fiis.vprm.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sesiones")
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sesion")
    private Integer idSesion;

    @Column(name = "nombre_sesion", nullable = false, length = 150)
    private String nombreSesion;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

@Column(name = "fecha_inicio")
    private LocalDateTime horaInicio = LocalDateTime.now();

    @Column(name = "fecha_fin")
    private LocalDateTime horaFin;

    public Sesion() {}

    public Integer getIdSesion() { return idSesion; }
    public void setIdSesion(Integer idSesion) { this.idSesion = idSesion; }

    public String getNombreSesion() { return nombreSesion; }
    public void setNombreSesion(String nombreSesion) { this.nombreSesion = nombreSesion; }

    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public LocalDateTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalDateTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalDateTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalDateTime horaFin) { this.horaFin = horaFin; }

    
}