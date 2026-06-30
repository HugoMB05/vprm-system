package com.fiis.vprm.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fiis.vprm.model.AsistenciaPuesto;
import com.fiis.vprm.model.Sesion;
import com.fiis.vprm.service.AsistenciaService;

import jakarta.servlet.http.HttpServletResponse;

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

// MODIFICADO: Versión blindada contra datos nulos y vacíos
    @GetMapping("/sesion/finalizar")
    public void finalizarSesion(HttpServletResponse response) throws IOException {
        // 1. Ejecutamos la lógica de negocio para cerrar la sesión
        Sesion sesionFinalizada = asistenciaService.finalizarSesion();

        if (sesionFinalizada == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No hay ninguna sesión activa para finalizar");
            return;
        }

        // 2. Configurar cabeceras HTTP para forzar la descarga del CSV
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"reporte_asistencia_vprm.csv\"");

        // 3. Obtener los puestos del servicio
        List<AsistenciaPuesto> puestos = asistenciaService.obtenerPuestosActuales();

        // 4. Construir y escribir el archivo CSV línea por línea de forma segura
        PrintWriter writer = response.getWriter();
        
        // Escribimos el BOM UTF-8 para Excel en Windows
        writer.write('\ufeff'); 

        // Encabezados
        writer.println("Modulo,Codigo Estudiante,Nombre Estudiante,Tiempo Presente (seg),Tiempo Ausencia (seg),Estado Final");

        // Rellenar con validaciones estrictas de nulos
        if (puestos != null) {
            for (AsistenciaPuesto puesto : puestos) {
                if (puesto == null) continue;

                // Validamos si el puesto tiene un estudiante asociado
                String codigo = "Sin registro";
                String nombre = "Vacio";
                if (puesto.getEstudiante() != null) {
                    codigo = puesto.getEstudiante().getCodigoEstudiante() != null ? puesto.getEstudiante().getCodigoEstudiante() : "Sin codigo";
                    nombre = puesto.getEstudiante().getNombre() != null ? puesto.getEstudiante().getNombre() : "Sin nombre";
                }

                // Validamos los tiempos para que nunca manden error si son nulos
                int tiempoPresencia = puesto.getTiempoPresenteSeg() != null ? puesto.getTiempoPresenteSeg() : 0;
                int tiempoAusencia = puesto.getTiempoAusenciaSeg() != null ? puesto.getTiempoAusenciaSeg() : 0;
                String estado = puesto.getEstadoActual() != null ? puesto.getEstadoActual() : "Desconocido";

                writer.println(String.format("%d,%s,%s,%d,%d,%s",
                        puesto.getIdModulo() != null ? puesto.getIdModulo() : 0,
                        codigo,
                        nombre,
                        tiempoPresencia,
                        tiempoAusencia,
                        estado
                ));
            }
        }

        writer.flush();
        writer.close();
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