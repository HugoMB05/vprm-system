package com.fiis.vprm.controller;

import com.fiis.vprm.model.AsistenciaPuesto;
import com.fiis.vprm.model.Sesion;
import com.fiis.vprm.service.AsistenciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/asistencia")
@CrossOrigin(origins = "*") // Permite solicitudes desde cualquier origen local en desarrollo
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    // Endpoint para iniciar la sesión de clase
    @PostMapping("/sesion/iniciar")
    public ResponseEntity<?> iniciarSesion(@RequestBody Map<String, Object> payload) {
        String nombre = (String) payload.get("nombre");
        Integer duracion = (Integer) payload.get("duracion");

        if (nombre == null || duracion == null) {
            return ResponseEntity.badRequest().body("Faltan parámetros obligatorios: nombre o duracion");
        }

        Sesion nuevaSesion = asistenciaService.iniciarSesion(nombre, duracion);
        return ResponseEntity.ok(nuevaSesion);
    }

    // Endpoint para finalizar la sesión actual
    @PostMapping("/sesion/finalizar")
    public ResponseEntity<?> finalizarSesion() {
        Sesion sesionFinalizada = asistenciaService.finalizarSesion();
        if (sesionFinalizada == null) {
            return ResponseEntity.badRequest().body("No hay ninguna sesión activa para finalizar");
        }
        return ResponseEntity.ok(sesionFinalizada);
    }

    // Endpoint para obtener el estado actual de los 2 puestos en cualquier momento
    @GetMapping("/puestos")
    public ResponseEntity<List<AsistenciaPuesto>> obtenerPuestos() {
        return ResponseEntity.ok(asistenciaService.obtenerPuestosActuales());
    }

    // Endpoint rápido para verificar en la web si el servidor está rastreando una clase activa
    @GetMapping("/sesion/estado")
    public ResponseEntity<Map<String, Boolean>> verificarEstado() {
        return ResponseEntity.ok(Map.of("activa", asistenciaService.isSesionActiva()));
    }
}