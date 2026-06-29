package com.fiis.vprm.repository;

import com.fiis.vprm.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SesionRepository extends JpaRepository<Sesion, Integer> {
    // Obtiene la última sesión creada para saber cuál es la clase activa
    Optional<Sesion> findFirstByOrderByHoraInicioDesc();
}