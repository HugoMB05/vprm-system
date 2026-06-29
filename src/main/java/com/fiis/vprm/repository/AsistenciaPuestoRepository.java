package com.fiis.vprm.repository;

import com.fiis.vprm.model.AsistenciaPuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsistenciaPuestoRepository extends JpaRepository<AsistenciaPuesto, Integer> {
    // Busca el registro de un módulo específico en la sesión actual
    Optional<AsistenciaPuesto> findBySesionIdSesionAndIdModulo(Integer idSesion, Integer idModulo);
    
    // Trae todos los puestos asociados a una sesión para mostrarlos en el plano del aula
    List<AsistenciaPuesto> findBySesionIdSesion(Integer idSesion);
}