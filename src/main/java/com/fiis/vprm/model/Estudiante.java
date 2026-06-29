package com.fiis.vprm.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @Column(name = "codigo_estudiante", length = 10)
    private String codigoEstudiante;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "huella_id", unique = true, nullable = false)
    private Integer huellaId;

    public Estudiante() {}

    public Estudiante(String codigoEstudiante, String nombre, Integer huellaId) {
        this.codigoEstudiante = codigoEstudiante;
        this.nombre = nombre;
        this.huellaId = huellaId;
    }

    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getHuellaId() { return huellaId; }
    public void setHuellaId(Integer huellaId) { this.huellaId = huellaId; }
}