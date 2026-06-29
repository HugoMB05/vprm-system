package com.fiis.vprm.repository;

import com.fiis.vprm.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, String> {
    // Método personalizado para buscar al alumno por el ID de huella digital del sensor
    Optional<Estudiante> findByHuellaId(Integer huellaId);
}