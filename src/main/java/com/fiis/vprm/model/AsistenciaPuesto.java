package com.fiis.vprm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asistencia_puestos")
public class AsistenciaPuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia")
    private Integer idAsistencia;

    @ManyToOne
    @JoinColumn(name = "id_sesion")
    private Sesion sesion;

    @Column(name = "id_modulo", nullable = false)
    private Integer idModulo;

    @ManyToOne
    @JoinColumn(name = "codigo_estudiante", referencedColumnName = "codigo_estudiante")
    private Estudiante estudiante;

    @Column(name = "hora_registro_huella")
    private LocalDateTime horaRegistroHuella;

    @Column(name = "tiempo_presente_seg")
    private Integer tiempoPresenteSeg = 0;

    @Column(name = "tiempo_ausencia_seg")
    private Integer tiempoAusenciaSeg = 0;

    @Column(name = "estado_actual", length = 20)
    private String estadoActual = "Disponible";

    public AsistenciaPuesto() {}

    public Integer getIdAsistencia() { return idAsistencia; }
    public void setIdAsistencia(Integer idAsistencia) { this.idAsistencia = idAsistencia; }

    public Sesion getSesion() { return sesion; }
    public void setSesion(Sesion sesion) { this.sesion = sesion; }

    public Integer getIdModulo() { return idModulo; }
    public void setIdModulo(Integer idModulo) { this.idModulo = idModulo; }

    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }

    public LocalDateTime getHoraRegistroHuella() { return horaRegistroHuella; }
    public void setHoraRegistroHuella(LocalDateTime horaRegistroHuella) { this.horaRegistroHuella = horaRegistroHuella; }

    public Integer getTiempoPresenteSeg() { return tiempoPresenteSeg; }
    public void setTiempoPresenteSeg(Integer tiempoPresenteSeg) { this.tiempoPresenteSeg = tiempoPresenteSeg; }

    public Integer getTiempoAusenciaSeg() { return tiempoAusenciaSeg; }
    public void setTiempoAusenciaSeg(Integer tiempoAusenciaSeg) { this.tiempoAusenciaSeg = tiempoAusenciaSeg; }

    public String getEstadoActual() { return estadoActual; }
    public void setEstadoActual(String estadoActual) { this.estadoActual = estadoActual; }
}